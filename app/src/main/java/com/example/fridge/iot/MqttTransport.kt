package com.example.fridge.iot

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 物联网 Broker 配置。
 * 默认连公共测试服务器 broker.emqx.io，也可以在界面上改成自己电脑上的 Mosquitto（模拟器用 10.0.2.2）。
 */
data class BrokerConfig(
    val useLoopback: Boolean = false,
    val host: String = "broker.emqx.io",
    val port: Int = 1883,
    val deviceId: String = "fridge-01",
    val topicPrefix: String = "fridge"
) {
    /** 设备 → App：传感器上报 */
    val telemetryTopic: String get() = "$topicPrefix/$deviceId/telemetry"

    /** App → 设备：远程控制指令 */
    val commandTopic: String get() = "$topicPrefix/$deviceId/cmd"
}

/** 一条 MQTT 消息（topic + 文本负载） */
data class BrokerMessage(val topic: String, val payload: String)

sealed interface LinkState {
    data object Idle : LinkState
    data object Connecting : LinkState
    data object Connected : LinkState
    data class Failed(val reason: String) : LinkState
}

/**
 * 传输层抽象：真实 MQTT 与本地回环共用同一套发布/订阅语义，
 * 页面与业务代码不关心消息到底是走 TCP 还是走内存。
 */
interface MqttTransport {

    val state: StateFlow<LinkState>

    val incoming: SharedFlow<BrokerMessage>

    fun connect(config: BrokerConfig)

    fun disconnect()

    fun publish(topic: String, payload: String)

    fun subscribe(topicFilter: String)
}

/**
 * 本地回环传输：发布的消息不出手机，直接投递给自己订阅的主题。
 * 用于课堂无网络时演示完整的「设备上报 → App 展示 → 下发指令」闭环。
 */
class LoopbackTransport : MqttTransport {

    private val _state = MutableStateFlow<LinkState>(LinkState.Idle)
    override val state: StateFlow<LinkState> = _state.asStateFlow()

    private val _incoming = MutableSharedFlow<BrokerMessage>(extraBufferCapacity = 64)
    override val incoming: SharedFlow<BrokerMessage> = _incoming.asSharedFlow()

    private val filters = java.util.concurrent.CopyOnWriteArraySet<String>()

    override fun connect(config: BrokerConfig) {
        _state.value = LinkState.Connecting
        _state.value = LinkState.Connected
    }

    override fun disconnect() {
        _state.value = LinkState.Idle
    }

    override fun subscribe(topicFilter: String) {
        filters += topicFilter
    }

    override fun publish(topic: String, payload: String) {
        if (_state.value != LinkState.Connected) return
        filters.filter { topicMatches(it, topic) }
            .forEach { _incoming.tryEmit(BrokerMessage(topic, payload)) }
    }
}

/** 支持 MQTT 的 + 与 # 通配符的主题匹配 */
fun topicMatches(filter: String, topic: String): Boolean {
    val f = filter.split('/')
    val t = topic.split('/')
    for (i in f.indices) {
        if (f[i] == "#") return true
        if (i >= t.size) return false
        if (f[i] != "+" && f[i] != t[i]) return false
    }
    return f.size == t.size
}
