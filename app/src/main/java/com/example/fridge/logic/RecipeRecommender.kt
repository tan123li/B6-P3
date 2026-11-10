package com.example.fridge.logic

import com.example.fridge.data.model.Ingredient
import com.example.fridge.data.model.MealType
import com.example.fridge.data.model.Recipe
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.min
import kotlin.math.roundToInt

/** 当前属于哪个餐段。阈值设得宽松点，跨一个小时也能命中，模拟器时区不准也不容易落 NIGHT */
enum class MealPeriod(val zh: String) {
    BREAKFAST("早餐"),   // 6:00 - 10:30
    LUNCH("午餐"),       // 10:30 - 14:30
    DINNER("晚餐"),      // 16:30 - 21:30
    NIGHT("夜宵")        // 其他时段
}

/** 固定用上海时区，不依赖模拟器或手机的系统时区设置 */
private val SHANGHAI = ZoneId.of("Asia/Shanghai")

/** 根据当前北京时间判断属于哪个餐段 */
object MealClock {
    fun current(time: LocalTime = LocalTime.now(SHANGHAI)): MealPeriod = when {
        time in LocalTime.of(6, 0)..LocalTime.of(10, 30) -> MealPeriod.BREAKFAST
        time in LocalTime.of(10, 31)..LocalTime.of(14, 30) -> MealPeriod.LUNCH
        time in LocalTime.of(16, 31)..LocalTime.of(21, 30) -> MealPeriod.DINNER
        else -> MealPeriod.NIGHT
    }

    /** 当前餐段对应的 Recipe.mealType 值（用于匹配） */
    fun currentMealType(time: LocalTime = LocalTime.now(SHANGHAI)): MealType = when (current(time)) {
        MealPeriod.BREAKFAST -> MealType.BREAKFAST
        MealPeriod.LUNCH -> MealType.LUNCH
        MealPeriod.DINNER -> MealType.DINNER
        MealPeriod.NIGHT -> MealType.ANY
    }
}

/** 一条推荐结果，连同"为什么推荐"的明细一起给 UI 展示 */
data class RecommendResult(
    val recipe: Recipe,
    val matched: List<String>,   // 冰箱里有的食材
    val missing: List<String>,   // 还缺的食材
    val expiring: List<String>,  // 命中的临期食材（救急用）
    val score: Int,              // 0~100 推荐度
    val mealMatch: String?,      // 时段匹配提示
    val group: Group             // 所属分组（决定排序位置）
) {
    enum class Group(val zh: String) {
        TOP("现在推荐吃"),           // 能做 + 时段完美匹配
        MATCHABLE("现有食材能做"),    // 能做 + 时段不匹配
        INSPIRATION("给你灵感")       // 食材少/没有的灵感推荐
    }
}

/**
 * 智能推荐算法（纯本地，不需要联网）。
 *
 * 排序核心：时段是硬优先级，食材覆盖决定档内顺序。
 * 四档排序（从优到劣）：
 *   1. TOP       —— 能做 + 时段完美匹配（午餐时间能做的午餐菜）
 *   2. MATCHABLE —— 能做 + 时段不匹配（早餐时间能做的午餐菜）
 *   3. INSPIRATION + 时段匹配 —— 没食材但对这个时段合适的灵感菜
 *   4. INSPIRATION + 时段不匹配 —— 给灵感但完全不是这个时段的
 *
 * 打分（同档内用来排序，满分 100）：
 *  - 食材覆盖率 × 40 分（以前 60，降低食材的统治力）
 *  - 时段匹配 +30 分（大幅提高时段的权重）
 *  - 临期加分（+7/种，上限 20）
 *  - 全齐奖励 +10 分
 */
object RecipeRecommender {

    private const val MATCHABLE_RATIO = 0.3  // 30% 以上食材算"能做"

    fun recommend(
        ingredients: List<Ingredient>,
        recipes: List<Recipe>,
        today: LocalDate = LocalDate.now(),
        now: LocalTime = LocalTime.now(SHANGHAI)
    ): List<RecommendResult> {
        val currentMealType = MealClock.currentMealType(now)
        val period = MealClock.current(now)

        // 过期食材不能吃了，不参与匹配
        val usable = ingredients.filter {
            ExpiryChecker.status(it, today) != ExpiryStatus.EXPIRED
        }
        val stockNames = usable.map { it.name.trim() }.toSet()
        val expiringNames = usable
            .filter { ExpiryChecker.status(it, today) == ExpiryStatus.SOON }
            .map { it.name.trim() }
            .toSet()

        val results = recipes.mapNotNull { recipe ->
            val required = recipe.ingredientList()
            if (required.isEmpty()) return@mapNotNull null

            val matched = required.filter { it in stockNames }
            val missing = required.filter { it !in stockNames }
            val expiring = matched.filter { it in expiringNames }

            val ratio = if (required.isNotEmpty()) matched.size.toDouble() / required.size else 0.0

            // 时段是否完美匹配（ANY 不算"不匹配"，算通用菜）
            val recipeMeal = recipe.mealTypeEnum()
            val isPerfectMealMatch = recipeMeal == currentMealType
            val isAnyMeal = recipeMeal == MealType.ANY

            var score = (ratio * 40).roundToInt()          // 覆盖率 40 分封顶
            score += min(expiring.size * 7, 20)            // 临期救急最多 20 分
            if (missing.isEmpty()) score += 10             // 全齐奖励

            // 时段硬加成 + 生成提示
            val mealMatch = when {
                isPerfectMealMatch -> {
                    score += 30
                    "现在是${period.zh}时间，这道菜适合${recipeMeal.zh}"
                }
                isAnyMeal -> null
                else -> "这道菜更适合${recipeMeal.zh}"
            }

            // 分组逻辑（时段是硬优先级维度）
            val canMake = ratio >= MATCHABLE_RATIO || expiring.isNotEmpty()
            val group: RecommendResult.Group = when {
                canMake && (isPerfectMealMatch || isAnyMeal) -> RecommendResult.Group.TOP
                canMake -> RecommendResult.Group.MATCHABLE
                else -> RecommendResult.Group.INSPIRATION
            }

            RecommendResult(
                recipe = recipe,
                matched = matched,
                missing = missing,
                expiring = expiring,
                score = score.coerceAtMost(100),
                mealMatch = mealMatch,
                group = group
            )
        }

        // 主排序：按 Group 档位（TOP > MATCHABLE > INSPIRATION）
        // 档位内：时段匹配的先，再按 score 降序，再按 missing 升序（缺得少的靠前）
        return results.sortedWith(
            compareBy<RecommendResult> {
                when (it.group) {
                    RecommendResult.Group.TOP -> 0
                    RecommendResult.Group.MATCHABLE -> 1
                    RecommendResult.Group.INSPIRATION -> 2
                }
            }
                .thenByDescending { r ->
                    val recipeMeal = r.recipe.mealTypeEnum()
                    if (recipeMeal == currentMealType || recipeMeal == MealType.ANY) 1 else 0
                }
                .thenByDescending { it.score }
                .thenBy { it.missing.size }
        )
    }
}
