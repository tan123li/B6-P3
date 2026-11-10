package com.example.fridge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * 食材库存。
 * 到期日用 epochDay（Long）存储，Room 里比较和排序都方便，
 * 需要展示时再转回 LocalDate。
 */
@Entity(tableName = "ingredients")
data class Ingredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val expiryEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
) {
    val expiryDate: LocalDate
        get() = LocalDate.ofEpochDay(expiryEpochDay)
}

/** 适合的餐段 */
enum class MealType(val zh: String) {
    BREAKFAST("早餐"),
    LUNCH("午餐"),
    DINNER("晚餐"),
    ANY("全天")
}

/**
 * 菜谱。
 * requiredIngredients 用顿号分隔存成一个字符串，课程项目够用，
 * 省去了再做一张关联表的复杂度。
 * mealType 标记这道菜适合哪个餐段，推荐算法会优先匹配。
 */
@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val desc: String,
    val steps: String,
    val requiredIngredients: String,
    val cookMinutes: Int,
    val mealType: String = MealType.ANY.name
) {
    fun ingredientList(): List<String> =
        requiredIngredients.split("、").map { it.trim() }.filter { it.isNotEmpty() }

    fun mealTypeEnum(): MealType = try { MealType.valueOf(mealType) } catch (_: Exception) { MealType.ANY }
}

/**
 * 用户吃过的记录。用来生成营养周报。
 * 每条 = 某一天的某一餐吃了哪道菜。
 */
@Entity(tableName = "eaten_records")
data class EatenRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val recipeName: String,       // 冗余存一下名字，展示时不用再 join 菜谱表
    val dateEpochDay: Long,       // 哪一天吃的
    val mealType: String,         // 吃的哪个餐段（对应 MealType 枚举名）
    val createdAt: Long = System.currentTimeMillis()
)
