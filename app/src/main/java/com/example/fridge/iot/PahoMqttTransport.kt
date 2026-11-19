package com.example.fridge.iot

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.eclipse.paho.client.mqttv3.MqttMessage as PahoMessage
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 真实的 MQTT 传输：基于 Eclipse Paho Java 客户端，连接 Broker 收发消息。
 * 连接、发布都放在 IO 线程，避免阻塞主线程。
 */
class PahoMqttTransport : MqttTransport {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow<LinkState>(LinkState.Idle)
    override val state: StateFlow<LinkState> = _state.asStateFlow()

    private val _incoming = MutableSharedFlow<BrokerMessage>(extraBufferCapacity = 64)
    override val incoming: SharedFlow<BrokerMessage> = _incoming.asSharedFlow()

    private val filters = CopyOnWriteArraySet<String>()
    private val connecting = AtomicBoolean(false)

    @Volatile
    private var client: MqttClient? = null

    override fun connect(config: BrokerConfig) {
        if (!connecting.compareAndSet(false, true)) return
        _state.value = LinkState.Connecting
        scope.launch {
            try {
                closeClient()
                val url = "tcp://${config.host}:${config.port}"
                val newClient = MqttClient(
                    url,
                    "fridge-app-${System.currentTimeMillis()}",
                    MemoryPersistence()
                )
                newClient.setTimeToWait(5000)
                newClient.setCallback(object : MqttCallbackExtended {
                    override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                        // 首次连接和自动重连都走这里，统一恢复订阅
                        runCatching { subscribeAll(newClient) }
                        _state.value = LinkState.Connected
                    }

                    override fun connectionLost(cause: Throwable?) {
                        if (client != null) {
                            _state.value = LinkState.Failed("连接断开：${cause?.message ?: "网络异常"}")
                        }
                    }

                    override fun messageArrived(topic: String, message: PahoMessage) {
                        _incoming.tryEmit(
                            BrokerMessage(topic, message.payload.toString(Charsets.UTF_8))
                        )
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) = Unit
                })
                val options = MqttConnectOptions().apply {
                    isAutomaticReconnect = true
                    isCleanSession = true
                    connectionTimeout = 6
                    keepAliveInterval = 30
                }
                newClient.connect(options)
                client = newClient
            } catch (e: Exception) {
                _state.value = LinkState.Failed(e.message ?: "无法连接 Broker")
                runCatching { client?.close() }
                client = null
            } finally {
                connecting.set(false)
            }
        }
    }

    override fun disconnect() {
        scope.launch {
            closeClient()
            _state.value = LinkState.Idle
        }
    }

    override fun publish(topic: String, payload: String) {
        val current = client ?: return
        scope.launch {
            runCatching {
                if (current.isConnected) {
                    val message = PahoMessage(payload.toByteArray(Charsets.UTF_8))
                    message.qos = 1
                    current.publish(topic, message)
                }
            }
        }
    }

    override fun subscribe(topicFilter: String) {
        filters += topicFilter
        val current = client
        if (current != null) {
            scope.launch { runCatching { subscribeAll(current) } }
        }
    }

    private fun subscribeAll(target: MqttClient) {
        if (filters.isEmpty()) return
        target.subscribe(filters.toTypedArray(), IntArray(filters.size) { 1 })
    }

    private fun closeClient() {
        val current = client ?: return
        client = null
        runCatching { if (current.isConnected) current.disconnect() }
        runCatching { current.close() }
    }
}
