package com.example.fridge.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.fridge.data.db.AppDatabase
import com.example.fridge.data.model.EatenRecord
import com.example.fridge.data.model.Ingredient
import com.example.fridge.data.model.Recipe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** 种子菜谱版本号，菜谱列表变了就加 1，App 启动时会自动清空重建 */
private const val SEED_VERSION = 3
private val SEED_VERSION_KEY = intPreferencesKey("recipe_seed_version")

private val Context.seedDataStore by preferencesDataStore(name = "seed_info")

/**
 * 数据仓库：UI 层只跟它打交道，不直接碰 DAO。
 */
class FridgeRepository(private val db: AppDatabase, private val context: Context) {

    private val ingredientDao = db.ingredientDao()
    private val recipeDao = db.recipeDao()
    private val eatenDao = db.eatenRecordDao()

    fun observeIngredients(): Flow<List<Ingredient>> = ingredientDao.observeAll()

    fun observeRecipes(): Flow<List<Recipe>> = recipeDao.observeAll()

    suspend fun getIngredients(): List<Ingredient> = ingredientDao.getAll()

    suspend fun getIngredient(id: Long): Ingredient? = ingredientDao.getById(id)

    suspend fun getRecipe(id: Long): Recipe? = recipeDao.getById(id)

    suspend fun saveIngredient(ingredient: Ingredient): Long = ingredientDao.upsert(ingredient)

    suspend fun deleteIngredient(id: Long) = ingredientDao.deleteById(id)

    suspend fun saveRecipe(recipe: Recipe): Long = recipeDao.upsert(recipe)

    suspend fun deleteRecipe(id: Long) = recipeDao.deleteById(id)

    // ========== 饮食记录 ==========

    suspend fun saveEaten(record: EatenRecord): Long = eatenDao.insert(record)

    suspend fun getEatenSince(days: Long): List<EatenRecord> {
        val startDay = java.time.LocalDate.now().minusDays(days).toEpochDay()
        return eatenDao.getSince(startDay)
    }

    suspend fun hasEatenOnDay(recipeId: Long, epochDay: Long): Boolean =
        eatenDao.countOnDay(recipeId, epochDay) > 0

    fun observeEatenByDay(epochDay: Long) = eatenDao.observeByDay(epochDay)

    /**
     * 启动时检查种子版本，版本对不上就清空菜谱表重新注入。
     * 这样改菜谱列表后用户不用手动卸载重装 App 就能看到新菜谱。
     */
    suspend fun seedIfNeeded() {
        val currentVersion = context.seedDataStore.data.map { it[SEED_VERSION_KEY] ?: 0 }.first()
        if (currentVersion != SEED_VERSION || recipeDao.count() == 0) {
            recipeDao.deleteAll()
            recipeDao.insertAll(SeedData.recipes)
            context.seedDataStore.edit { it[SEED_VERSION_KEY] = SEED_VERSION }
        }
    }
}
