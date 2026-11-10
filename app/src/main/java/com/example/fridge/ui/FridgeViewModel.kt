package com.example.fridge.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fridge.FridgeApp
import com.example.fridge.data.model.Ingredient
import com.example.fridge.data.model.EatenRecord
import com.example.fridge.data.model.Recipe
import com.example.fridge.logic.ExpiryChecker
import com.example.fridge.logic.ExpiryReport
import com.example.fridge.logic.NutritionAnalyzer
import com.example.fridge.logic.NutritionReport
import com.example.fridge.logic.RecipeRecommender
import com.example.fridge.logic.RecommendResult
import com.example.fridge.notify.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 三个页面共用一个 ViewModel（都挂在 Activity 作用域），
 * 库存、菜谱、推荐、临期报告全部来自同一份 Room 数据流。
 */
class FridgeViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = (app as FridgeApp).repository

    private val ingredients = repository.observeIngredients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recipes = repository.observeRecipes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** 过期检测报告：库存一变就自动重算 */
    val expiryReport: StateFlow<ExpiryReport> = ingredients
        .map { ExpiryChecker.check(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            ExpiryReport(emptyList(), emptyList())
        )

    /** 智能推荐结果：库存或菜谱变化时自动重算 */
    @OptIn(ExperimentalCoroutinesApi::class)
    val recommendations: StateFlow<List<RecommendResult>> =
        combine(ingredients, recipes) { ings, rs ->
            RecipeRecommender.recommend(ings, rs)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventory = ingredients

    /** 周报刷新触发器：每记一次餐就 +1，驱动营养报告重算 */
    private val reportRefresh = MutableStateFlow(0L)

    /** 近 7 天营养周报：菜谱变化或打卡后自动重算 */
    val nutritionReport: StateFlow<NutritionReport?> =
        combine(recipes, reportRefresh) { rs, _ -> rs }
            .map { rs -> NutritionAnalyzer.analyze(repository.getEatenSince(7), rs) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    /** 记录"这道菜我吃过了"，按菜谱的餐段标签记入今天 */
    fun logEaten(recipe: Recipe) {
        viewModelScope.launch {
            runCatching {
                repository.saveEaten(
                    EatenRecord(
                        recipeId = recipe.id,
                        recipeName = recipe.name,
                        dateEpochDay = java.time.LocalDate.now().toEpochDay(),
                        mealType = recipe.mealType
                    )
                )
            }.onSuccess {
                reportRefresh.value++
            }.onFailure { error.value = "记录失败：${it.message}" }
        }
    }

    /** 一次性错误提示，页面收到后用 Snackbar 展示 */
    val error = MutableStateFlow<String?>(null)

    fun saveIngredient(ingredient: Ingredient) {
        viewModelScope.launch {
            runCatching { repository.saveIngredient(ingredient) }
                .onFailure { error.value = "保存失败：${it.message}" }
        }
    }

    fun deleteIngredient(id: Long) {
        viewModelScope.launch {
            runCatching { repository.deleteIngredient(id) }
                .onFailure { error.value = "删除失败：${it.message}" }
        }
    }

    fun saveRecipe(recipe: Recipe) {
        viewModelScope.launch {
            runCatching { repository.saveRecipe(recipe) }
                .onFailure { error.value = "保存菜谱失败：${it.message}" }
        }
    }

    fun deleteRecipe(id: Long) {
        viewModelScope.launch {
            runCatching { repository.deleteRecipe(id) }
                .onFailure { error.value = "删除菜谱失败：${it.message}" }
        }
    }

    fun consumeError() {
        error.value = null
    }

    /** 手动触发一次临期检查（演示"立即检查"按钮用） */
    fun checkExpiryNow() {
        ReminderScheduler.checkNow(getApplication())
    }
}
