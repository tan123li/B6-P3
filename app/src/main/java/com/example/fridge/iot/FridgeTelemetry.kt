package com.example.fridge.iot

import org.json.JSONObject
import java.util.Locale

/**
 * 智能冰箱上报的一帧传感器数据。
 * 设备侧发布到 fridge/{deviceId}/telemetry，报文示例：
 * {"temperature":4.2,"humidity":55,"doorOpen":false,"mode":"制冷","ts":1700000000000}
 */
data class FridgeTelemetry(
    val temperature: Double,
    val humidity: Int,
    val doorOpen: Boolean,
    val mode: String,
    val reportedAt: Long
) {

    fun toJson(): String = JSONObject().apply {
        put("temperature", "%.1f".format(Locale.US, temperature).toDouble())
        put("humidity", humidity)
        put("doorOpen", doorOpen)
        put("mode", mode)
        put("ts", reportedAt)
    }.toString()

    companion object {
        fun fromJson(payload: String): FridgeTelemetry? = runCatching {
            val json = JSONObject(payload)
            FridgeTelemetry(
                temperature = json.optDouble("temperature", 0.0),
                humidity = json.optInt("humidity", 0),
                doorOpen = json.optBoolean("doorOpen", false),
                mode = json.optString("mode", "制冷"),
                reportedAt = json.optLong("ts", System.currentTimeMillis())
            )
        }.getOrNull()
    }
}
