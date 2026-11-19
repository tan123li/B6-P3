package com.example.fridge.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.fridge.R
import com.example.fridge.logic.ExpiryReport

object NotificationHelper {

    private const val CHANNEL_ID = "expiry_reminder"
    private const val NOTIFICATION_ID = 1001

    private const val DEVICE_CHANNEL_ID = "device_alert"
    private const val DEVICE_NOTIFICATION_ID = 1002

    /** App 启动时就建好通知渠道（Android 8+ 必需，重复调用无副作用） */
    fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notify_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "食材过期 / 临期提醒"
        }
        manager.createNotificationChannel(channel)

        // 物联网设备告警：温度过高、门未关
        val deviceChannel = NotificationChannel(
            DEVICE_CHANNEL_ID,
            context.getString(R.string.device_alert_channel),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "智能冰箱温度异常 / 门磁告警"
        }
        manager.createNotificationChannel(deviceChannel)
    }

    /**
     * 检查当前能不能发通知。
     * Android 13（API 33）以下不需要运行时权限，直接放行。
     */
    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        val granted = context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return granted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** 发一条临期提醒通知，点击跳回主界面 */
    // 上面 canNotify() 已经做过运行时权限检查，这里抑制 lint 的静态告警
    @android.annotation.SuppressLint("MissingPermission")
    fun notifyExpiring(context: Context, report: ExpiryReport) {
        if (!report.hasProblem) return
        if (!canNotify(context)) return  // 没权限就静默跳过，App 内横幅会兜底

        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = context.getString(
            R.string.notify_text,
            report.expired.size,
            report.soon.size
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_nav_inventory)
            .setContentTitle(context.getString(R.string.notify_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    /** 物联网设备告警通知（温度过高 / 门未关），点击回到 App */
    @android.annotation.SuppressLint("MissingPermission")
    fun notifyDeviceAlert(context: Context, title: String, text: String) {
        if (!canNotify(context)) return

        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, DEVICE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_nav_device)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(DEVICE_NOTIFICATION_ID, notification)
    }
}
