package com.example.fridge

import android.app.Application
import com.example.fridge.data.FridgeRepository
import com.example.fridge.data.db.AppDatabase
import com.example.fridge.iot.FridgeMqttManager
import com.example.fridge.notify.NotificationHelper
import com.example.fridge.notify.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FridgeApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val repository: FridgeRepository by lazy {
        FridgeRepository(AppDatabase.get(this), this)
    }

    /** 物联网 MQTT 连接管理，整个 App 共用一个实例 */
    val mqtt: FridgeMqttManager by lazy { FridgeMqttManager(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        appScope.launch {
            // 检查种子版本，需要时自动清空重建菜谱表
            repository.seedIfNeeded()
        }
        // 注册每日一次的临期检查任务
        ReminderScheduler.scheduleDaily(this)
    }
}
