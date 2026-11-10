package com.example.fridge.logic

import com.example.fridge.data.model.Ingredient
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ExpiryStatus { EXPIRED, SOON, FRESH }

/** 一份检测结果：已过期列表 + 临期列表 */
data class ExpiryReport(
    val expired: List<Ingredient>,
    val soon: List<Ingredient>
) {
    val hasProblem: Boolean get() = expired.isNotEmpty() || soon.isNotEmpty()
}

/**
 * 过期检测的核心规则，纯函数不碰 Android 依赖，方便写单元测试。
 *
 * 规则：
 *  - 到期日早于今天        → 已过期
 *  - 距到期 ≤ SOON_DAYS 天 → 临期
 *  - 其余                  → 新鲜
 */
object ExpiryChecker {

    /** 临期阈值：3 天内到期的都算临期 */
    const val SOON_DAYS = 3

    fun daysLeft(ingredient: Ingredient, today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, ingredient.expiryDate)

    fun status(ingredient: Ingredient, today: LocalDate = LocalDate.now()): ExpiryStatus {
        val d = daysLeft(ingredient, today)
        return when {
            d < 0 -> ExpiryStatus.EXPIRED
            d <= SOON_DAYS -> ExpiryStatus.SOON
            else -> ExpiryStatus.FRESH
        }
    }

    /** 一次检测整份库存，分出"已过期"和"临期"两组 */
    fun check(ingredients: List<Ingredient>, today: LocalDate = LocalDate.now()): ExpiryReport {
        val expired = mutableListOf<Ingredient>()
        val soon = mutableListOf<Ingredient>()
        for (ing in ingredients) {
            when (status(ing, today)) {
                ExpiryStatus.EXPIRED -> expired.add(ing)
                ExpiryStatus.SOON -> soon.add(ing)
                ExpiryStatus.FRESH -> Unit
            }
        }
        return ExpiryReport(expired, soon)
    }
}
