package com.example.fridge.iot

import android.content.Context
import com.example.fridge.R
import com.example.fridge.notify.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

/**
 * 物联网联网中心：管理 MQTT 连接、订阅传感器数据、下发控制指令、异常告警。
 *
 * 挂在 Application 上，切换底部 Tab 不会断线。
 */
class FridgeMqttManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("iot_mqtt", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 真实 MQTT 通道 */
    private val paho = PahoMqttTransport()

    /** 本地回环通道（课堂无网络演示用） */
    private val loopback = LoopbackTransport()

    private var transport: MqttTransport? = null
    private var collectorJob: Job? = null
    private var simulatorJob: Job? = null

    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<BrokerConfig> = _config.asStateFlow()

    private val _linkState = MutableStateFlow<LinkState>(LinkState.Idle)
    val linkState: StateFlow<LinkState> = _linkState.asStateFlow()

    private val _telemetry = MutableStateFlow<FridgeTelemetry?>(null)
    val telemetry: StateFlow<FridgeTelemetry?> = _telemetry.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private val _simulating = MutableStateFlow(false)
    val simulating: StateFlow<Boolean> = _simulating.asStateFlow()

    private val _simulatedDoorOpen = MutableStateFlow(false)

    /** 模拟设备当前的门磁状态，供界面同步开关位置 */
    val simulatedDoorOpen: StateFlow<Boolean> = _simulatedDoorOpen.asStateFlow()

    // 模拟设备自身的运行状态
    private var simTemperature = 4.2
    private var simHumidity = 55
    private var simDoorOpen = false
    private var simMode = MODE_COOL

    private var doorOpenedAt: Long? = null
    private val lastAlertAt = mutableMapOf<String, Long>()
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

    /** 保存 Broker 配置（下次打开 App 仍然生效） */
    fun updateConfig(useLoopback: Boolean, host: String, port: Int, deviceId: String) {
        val cfg = BrokerConfig(
            useLoopback = useLoopback,
            host = host.trim().ifBlank { "broker.emqx.io" },
            port = if (port in 1..65535) port else 1883,
            deviceId = deviceId.trim().ifBlank { "fridge-01" }
        )
        _config.value = cfg
        prefs.edit()
            .putBoolean(KEY_LOOPBACK, cfg.useLoopback)
            .putString(KEY_HOST, cfg.host)
            .putInt(KEY_PORT, cfg.port)
            .putString(KEY_DEVICE, cfg.deviceId)
            .apply()
    }

    /** 用当前配置连接设备 */
    fun connect() {
        val cfg = _config.value
        stopCollector()
        stopSimulator(notify = false)
        transport?.disconnect()

        val target: MqttTransport = if (cfg.useLoopback) loopback else paho
        transport = target
        collectorJob = scope.launch {
            launch { target.state.collect { _linkState.value = it } }
            launch { target.incoming.collect { onMessage(it) } }
        }
        target.subscribe(cfg.telemetryTopic)
        target.subscribe(cfg.commandTopic)
        target.connect(cfg)

        if (cfg.useLoopback) {
            log("已启用本地回环演示，消息不出手机")
            // 演示模式下自动让手机扮演冰箱，连上就有数据
            setSimulating(true)
        } else {
            log("正在连接 tcp://${cfg.host}:${cfg.port} · 设备 ${cfg.deviceId}")
        }
    }

    fun disconnect() {
        stopSimulator(notify = false)
        transport?.disconnect()
        stopCollector()
        transport = null
        _linkState.value = LinkState.Idle
        log("已断开连接")
    }

    /** 下发远程控制指令：COOL / ECO / DEFROST */
    fun sendCommand(command: String) {
        val target = transport
        if (target == null || target.state.value != LinkState.Connected) {
            log("⚠ ${context.getString(R.string.device_need_connect)}")
            return
        }
        val payload = JSONObject().apply {
            put("cmd", command)
            put("from", "app")
            put("ts", System.currentTimeMillis())
        }.toString()
        target.publish(_config.value.commandTopic, payload)
        log("↑ 下发指令 $command")
    }

    /** 开关设备模拟器：手机扮演冰箱，定时向 telemetry 主题上报 */
    fun setSimulating(enabled: Boolean) {
        val wasRunning = simulatorJob != null
        stopSimulator(notify = false)

        if (!enabled) {
            _simulating.value = false
            if (wasRunning) log("模拟设备已停止上报")
            return
        }
        val target = transport
        if (target == null || target.state.value != LinkState.Connected) {
            _simulating.value = false
            log("⚠ 请先连接设备，再开启模拟上报")
            return
        }
        _simulating.value = true
        log("模拟设备开始上报（每 2 秒一帧）")
        simulatorJob = scope.launch {
            while (isActive) {
                publishSimulatedFrame(target)
                delay(2000)
            }
        }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    /** 手动模拟冰箱门开合：开门时冷气流失，温度会随之上升 */
    fun setSimulatedDoorOpen(open: Boolean) {
        if (simDoorOpen == open) return
        simDoorOpen = open
        _simulatedDoorOpen.value = open
        log(if (open) "设备门磁：打开" else "设备门磁：关闭")
    }

    // ---------------- 内部实现 ----------------

    private fun onMessage(message: BrokerMessage) {
        val cfg = _config.value
        when (message.topic) {
            cfg.telemetryTopic -> handleTelemetry(message.payload)
            cfg.commandTopic -> if (_simulating.value) handleDeviceCommand(message.payload)
        }
    }

    private fun handleTelemetry(payload: String) {
        val data = FridgeTelemetry.fromJson(payload)
        if (data == null) {
            log("⚠ 收到无法解析的数据：${payload.take(40)}")
            return
        }
        _telemetry.value = data
        log(
            "↓ 温度 ${formatTemperature(data.temperature)}°C · 湿度 ${data.humidity}% · " +
                "门磁${if (data.doorOpen) "打开" else "关闭"} · ${data.mode}"
        )
        checkAlerts(data)
    }

    private fun checkAlerts(data: FridgeTelemetry) {
        if (data.temperature > HIGH_TEMPERATURE) {
            alert(
                key = "temperature",
                title = context.getString(R.string.device_alert_temp_title),
                text = context.getString(
                    R.string.device_alert_temp_text,
                    formatTemperature(data.temperature)
                )
            )
        }
        if (data.doorOpen) {
            val openedAt = doorOpenedAt ?: System.currentTimeMillis().also { doorOpenedAt = it }
            if (System.currentTimeMillis() - openedAt > DOOR_ALERT_MS) {
                alert(
                    key = "door",
                    title = context.getString(R.string.device_alert_door_title),
                    text = context.getString(R.string.device_alert_door_text)
                )
            }
        } else {
            doorOpenedAt = null
        }
    }

    /** 同类告警 3 分钟内只提醒一次，避免每 2 秒刷一条通知 */
    private fun alert(key: String, title: String, text: String) {
        val now = System.currentTimeMillis()
        if (now - (lastAlertAt[key] ?: 0L) < ALERT_INTERVAL_MS) return
        lastAlertAt[key] = now
        log("⚠ $title")
        NotificationHelper.notifyDeviceAlert(context, title, text)
    }

    private fun publishSimulatedFrame(target: MqttTransport) {
        // 简化热力学模型：温度始终向当前模式的目标温度靠拢，门开时冷气流失、温度快速上升
        val targetTemperature = when (simMode) {
            MODE_ECO -> ECO_TEMPERATURE
            MODE_DEFROST -> DEFROST_TEMPERATURE
            else -> COOL_TEMPERATURE
        }
        val drift = if (simDoorOpen) {
            0.12
        } else {
            (targetTemperature - simTemperature) * 0.15
        }
        // 叠加小幅噪声，模拟真实传感器的抖动
        simTemperature = (simTemperature + drift + Random.nextDouble(-0.06, 0.06))
            .coerceIn(2.0, 9.5)
        simHumidity = (simHumidity + Random.nextInt(-2, 3)).coerceIn(35, 75)

        val frame = FridgeTelemetry(
            temperature = simTemperature,
            humidity = simHumidity,
            doorOpen = simDoorOpen,
            mode = simMode,
            reportedAt = System.currentTimeMillis()
        )
        target.publish(_config.value.telemetryTopic, frame.toJson())
    }

    /** 模拟设备收到指令后执行并回传新模式 */
    private fun handleDeviceCommand(payload: String) {
        val cmd = runCatching { JSONObject(payload).optString("cmd") }.getOrNull().orEmpty()
        if (cmd.isBlank()) return
        when (cmd.uppercase(Locale.US)) {
            CMD_COOL -> simMode = MODE_COOL
            CMD_ECO -> simMode = MODE_ECO
            CMD_DEFROST -> {
                simMode = MODE_DEFROST
                scope.launch {
                    delay(15_000)
                    if (simMode == MODE_DEFROST) simMode = MODE_COOL
                }
            }
            else -> return
        }
        log("设备已执行指令 $cmd，当前模式：$simMode")
    }

    private fun stopCollector() {
        collectorJob?.cancel()
        collectorJob = null
    }

    private fun stopSimulator(notify: Boolean) {
        val wasRunning = simulatorJob != null
        simulatorJob?.cancel()
        simulatorJob = null
        _simulating.value = false
        // 停止上报后门磁回到关闭状态，避免下次连接时残留「开门」
        simDoorOpen = false
        _simulatedDoorOpen.value = false
        // 门磁复位后同步清掉开门计时，避免下次开门立刻误报
        doorOpenedAt = null
        if (notify && wasRunning) log("模拟设备已停止上报")
    }

    private fun loadConfig(): BrokerConfig = BrokerConfig(
        useLoopback = prefs.getBoolean(KEY_LOOPBACK, false),
        host = prefs.getString(KEY_HOST, null) ?: "broker.emqx.io",
        port = prefs.getInt(KEY_PORT, 1883),
        deviceId = prefs.getString(KEY_DEVICE, null) ?: "fridge-01"
    )

    private fun formatTemperature(value: Double): String =
        String.format(Locale.US, "%.1f", value)

    private fun log(line: String) {
        val stamp = LocalTime.now().format(timeFormat)
        _logs.update { current -> (listOf("$stamp  $line") + current).take(MAX_LOGS) }
    }

    companion object {
        const val CMD_COOL = "COOL"
        const val CMD_ECO = "ECO"
        const val CMD_DEFROST = "DEFROST"

        // 模拟设备的运行模式与各模式的目标温度
        private const val MODE_COOL = "制冷"
        private const val MODE_ECO = "节能"
        private const val MODE_DEFROST = "除霜"
        private const val COOL_TEMPERATURE = 4.0
        private const val ECO_TEMPERATURE = 6.0
        private const val DEFROST_TEMPERATURE = 8.5

        private const val KEY_LOOPBACK = "loopback"
        private const val KEY_HOST = "host"
        private const val KEY_PORT = "port"
        private const val KEY_DEVICE = "device"

        private const val MAX_LOGS = 40
        private const val HIGH_TEMPERATURE = 8.0
        private const val DOOR_ALERT_MS = 60_000L
        private const val ALERT_INTERVAL_MS = 3 * 60_000L
    }
}
