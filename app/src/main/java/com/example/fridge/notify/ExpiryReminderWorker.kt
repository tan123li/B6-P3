package com.example.fridge.notify

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.fridge.data.db.AppDatabase
import com.example.fridge.logic.ExpiryChecker

/**
 * 后台过期提醒 Worker：从 Room 读库存 → 跑过期检测 → 有问题就发通知。
 * 整个流程不依赖网络，飞行模式下也能正常跑。
 */
class ExpiryReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = AppDatabase.get(applicationContext)
            val ingredients = db.ingredientDao().getAll()
            val report = ExpiryChecker.check(ingredients)
            if (report.hasProblem) {
                NotificationHelper.notifyExpiring(applicationContext, report)
            }
            Result.success()
        } catch (e: Exception) {
            // 偶发失败（比如数据库正被占用）时稍后重试
            Result.retry()
        }
    }
}
