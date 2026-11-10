package com.example.fridge.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.fridge.data.model.EatenRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface EatenRecordDao {

    @Insert
    suspend fun insert(record: EatenRecord): Long

    /** 取某一天的所有吃过记录（按餐段排） */
    @Query("SELECT * FROM eaten_records WHERE dateEpochDay = :epochDay ORDER BY mealType ASC")
    fun observeByDay(epochDay: Long): Flow<List<EatenRecord>>

    /** 过去 N 天的所有记录（从今天起往回推） */
    @Query("SELECT * FROM eaten_records WHERE dateEpochDay >= :startDay ORDER BY dateEpochDay DESC")
    suspend fun getSince(startDay: Long): List<EatenRecord>

    /** 某道菜是否在某一天已经记录过（防止重复打卡） */
    @Query("SELECT COUNT(*) FROM eaten_records WHERE recipeId = :recipeId AND dateEpochDay = :epochDay")
    suspend fun countOnDay(recipeId: Long, epochDay: Long): Int

    @Query("DELETE FROM eaten_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM eaten_records WHERE dateEpochDay >= :startDay")
    suspend fun clearSince(startDay: Long)
}
