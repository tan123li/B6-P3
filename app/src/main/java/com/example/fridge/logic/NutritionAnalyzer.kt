package com.example.fridge.logic

import com.example.fridge.data.model.EatenRecord
import com.example.fridge.data.model.Recipe

/**
 * 营养类别：按食材关键词粗分三大类。
 * 不做精确营养素计算（课程规模不需要），用"覆盖餐次数"衡量均衡度。
 */
enum class NutritionCategory(
    val zh: String,
    val keywords: List<String>,
    val foods: String,   // 建议补充的食材示例
    val tip: String
) {
    PROTEIN(
        "优质蛋白",
        listOf("鸡蛋", "蛋", "牛奶", "鸡胸肉", "鸡肉", "鸡翅", "牛肉", "猪肉", "排骨", "鱼", "鲈鱼", "虾", "豆腐", "豆浆", "火腿", "培根"),
        "鸡蛋、牛奶、鱼虾、豆制品",
        "蛋白质能维持肌肉和免疫力，长期吃太少容易没精神"
    ),
    VEG(
        "蔬果纤维",
        listOf("番茄", "青椒", "黄瓜", "西兰花", "菠菜", "白菜", "生菜", "茄子", "洋葱", "胡萝卜", "木耳", "香菇", "芹菜", "韭菜", "冬瓜", "南瓜", "丝瓜", "豆芽", "芦笋", "玉米", "油麦菜",
            "苹果", "香蕉", "橙子", "草莓", "芒果", "菠萝", "雪梨", "木瓜", "葡萄", "西瓜", "猕猴桃", "蓝莓"),
        "绿叶菜、番茄、西兰花、苹果、橙子",
        "蔬果提供膳食纤维和维生素，帮助消化、增强抵抗力"
    ),
    CARB(
        "碳水主食",
        listOf("米饭", "面条", "米", "粥", "燕麦", "馒头", "面包", "红薯", "紫薯", "粉条", "意面", "土豆"),
        "米饭、面条、燕麦、红薯",
        "主食是主要能量来源，吃太少容易饿、注意力下降"
    )
}

/** 周报结果：各类别覆盖了多少餐 + 补充建议 */
data class NutritionReport(
    val days: Int,
    val totalMeals: Int,
    /** 每个类别覆盖的餐次数（一餐可同时覆盖多个类别） */
    val categoryCounts: Map<NutritionCategory, Int>,
    /** 给用户的补充建议（已按优先级排序，最缺的排前面） */
    val suggestions: List<String>,
    /** 最缺的那个类别，UI 用来高亮"今天该补 X" */
    val weakest: NutritionCategory?,
    /** 近 N 天的明细，UI 直接展示 */
    val recentMeals: List<EatenRecord>
)

/**
 * 营养周报分析（纯本地规则引擎）。
 *
 * 逻辑：把每条饮食记录对应菜谱的食材，按关键词归入三大营养类别；
 * 统计近 7 天每个类别"覆盖了几餐"，覆盖率低于 40% 就认为偏少，生成补充建议。
 */
object NutritionAnalyzer {

    /** 类别覆盖率低于该值就提醒用户补充 */
    private const val LOW_RATIO = 0.4

    fun analyze(
        records: List<EatenRecord>,
        recipes: List<Recipe>,
        days: Int = 7
    ): NutritionReport {
        val recipeById = recipes.associateBy { it.id }

        // 每餐覆盖了哪些类别（一餐可覆盖多类）
        val counts = mutableMapOf<NutritionCategory, Int>().withDefault { 0 }
        var validMeals = 0

        for (record in records) {
            val recipe = recipeById[record.recipeId] ?: continue  // 菜谱被删了，跳过
            val covered = categoriesOf(recipe)
            if (covered.isEmpty()) continue
            validMeals++
            covered.forEach { counts[it] = counts.getValue(it) + 1 }
        }

        // 没记录的类别补 0
        NutritionCategory.entries.forEach { counts.putIfAbsent(it, 0) }

        // 按覆盖率从低到高找出偏缺的类别并生成建议
        val deficient = NutritionCategory.entries
            .sortedBy { counts.getValue(it).toDouble() / validMeals.coerceAtLeast(1) }
            .filter {
                validMeals > 0 &&
                    counts.getValue(it).toDouble() / validMeals < LOW_RATIO
            }

        val suggestions = deficient.map { cat ->
            "本周${cat.zh}吃得偏少（${counts.getValue(cat)}/$validMeals 餐），建议补充：${cat.foods}。${cat.tip}"
        }

        return NutritionReport(
            days = days,
            totalMeals = validMeals,
            categoryCounts = counts,
            suggestions = suggestions,
            weakest = deficient.firstOrNull(),
            recentMeals = records.sortedByDescending { it.dateEpochDay }
        )
    }

    /** 一道菜覆盖了哪些营养类别（按食材关键词匹配） */
    fun categoriesOf(recipe: Recipe): Set<NutritionCategory> {
        val result = mutableSetOf<NutritionCategory>()
        for (ingredient in recipe.ingredientList()) {
            for (cat in NutritionCategory.entries) {
                if (cat.keywords.any { k -> ingredient.contains(k) }) {
                    result.add(cat)
                }
            }
        }
        return result
    }
}
