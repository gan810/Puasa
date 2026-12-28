package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SehatSunnahDao {
    // Custom Foods
    @Query("SELECT * FROM custom_foods ORDER BY createdAt DESC")
    fun observeCustomFoods(): Flow<List<CustomFoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFood(food: CustomFoodEntity)

    @Query("DELETE FROM custom_foods WHERE id = :id")
    suspend fun deleteCustomFood(id: String)

    // Meal Logs
    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY createdAt ASC")
    fun observeMealLogs(dateKey: String): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(log: MealLogEntity)

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Long)

    @Query("DELETE FROM meal_logs WHERE dateKey = :dateKey")
    suspend fun clearMealLogsForDate(dateKey: String)

    // Water
    @Query("SELECT glasses FROM water_logs WHERE dateKey = :dateKey")
    fun observeWaterCount(dateKey: String): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLog(log: WaterLogEntity)

    // Exercise Checks
    @Query("SELECT * FROM exercise_checks WHERE dateKey = :dateKey")
    fun observeExerciseChecks(dateKey: String): Flow<List<ExerciseCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseCheck(check: ExerciseCheckEntity)

    @Query("DELETE FROM exercise_checks WHERE dateKey = :dateKey")
    suspend fun clearExerciseChecksForDate(dateKey: String)

    // Custom Exercises
    @Query("SELECT * FROM custom_exercises WHERE dateKey = :dateKey ORDER BY createdAt ASC")
    fun observeCustomExercises(dateKey: String): Flow<List<CustomExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomExercise(exercise: CustomExerciseEntity)

    @Query("UPDATE custom_exercises SET isDone = :isDone WHERE id = :id")
    suspend fun updateCustomExerciseDone(id: String, isDone: Boolean)

    @Query("DELETE FROM custom_exercises WHERE id = :id")
    suspend fun deleteCustomExercise(id: String)

    @Query("DELETE FROM custom_exercises WHERE dateKey = :dateKey")
    suspend fun clearCustomExercisesForDate(dateKey: String)

    // Scan History
    @Query("SELECT * FROM scan_history ORDER BY createdAt DESC LIMIT 30")
    fun observeScanHistory(): Flow<List<ScanHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanHistory(item: ScanHistoryEntity)

    @Query("DELETE FROM scan_history")
    suspend fun clearScanHistory()

    // Weekly Checks
    @Query("SELECT * FROM weekly_checks")
    fun observeWeeklyChecks(): Flow<List<WeeklyCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeeklyCheck(check: WeeklyCheckEntity)
}
