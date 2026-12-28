package com.example.data.repository

import com.example.data.DefaultData
import com.example.data.local.CustomExerciseEntity
import com.example.data.local.CustomFoodEntity
import com.example.data.local.ExerciseCheckEntity
import com.example.data.local.MealLogEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ScanHistoryEntity
import com.example.data.local.SehatSunnahDao
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeeklyCheckEntity
import com.example.data.model.AppPreferences
import com.example.data.model.ExerciseItem
import com.example.data.model.FoodAnalysisResult
import com.example.data.model.FoodItem
import com.example.data.model.MealLogEntry
import com.example.data.model.ScanHistoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SehatSunnahRepository(
    private val dao: SehatSunnahDao,
    private val preferencesManager: PreferencesManager
) {
    val preferences: Flow<AppPreferences> = preferencesManager.preferences

    val allFoods: Flow<List<FoodItem>> = dao.observeCustomFoods().map { custom ->
        val mapped = custom.map {
            FoodItem(
                id = it.id,
                name = it.name,
                portion = it.portion,
                calories = it.calories,
                protein = it.protein,
                carbs = it.carbs,
                fat = it.fat,
                category = it.category,
                isCustom = true
            )
        }
        mapped + DefaultData.DEFAULT_FOODS
    }

    fun observeMealLogs(dateKey: String): Flow<List<MealLogEntry>> =
        dao.observeMealLogs(dateKey).map { list ->
            list.map {
                MealLogEntry(
                    id = it.id,
                    dateKey = it.dateKey,
                    foodId = it.foodId,
                    name = it.name,
                    portion = it.portion,
                    calories = it.calories,
                    protein = it.protein,
                    carbs = it.carbs,
                    fat = it.fat,
                    slotKey = it.slotKey,
                    timeText = it.timeText
                )
            }
        }

    fun observeWaterCount(dateKey: String): Flow<Int> =
        dao.observeWaterCount(dateKey).map { it ?: 0 }

    fun observeExerciseChecks(dateKey: String): Flow<Map<String, Boolean>> =
        dao.observeExerciseChecks(dateKey).map { list ->
            list.associate { it.exerciseId to it.isDone }
        }

    fun observeCustomExercises(dateKey: String): Flow<List<ExerciseItem>> =
        dao.observeCustomExercises(dateKey).map { list ->
            list.map {
                ExerciseItem(
                    id = it.id,
                    name = it.name,
                    durationMinutes = it.durationMinutes,
                    calories = it.calories,
                    recommendedTime = it.recommendedTime,
                    description = "Olahraga kustom • ${it.durationMinutes} menit",
                    emoji = "⭐",
                    isCustom = true,
                    isCompleted = it.isDone
                )
            }
        }

    val scanHistory: Flow<List<ScanHistoryItem>> = dao.observeScanHistory().map { list ->
        list.map {
            ScanHistoryItem(
                id = it.id,
                name = it.name,
                portion = it.portion,
                calories = it.calories,
                protein = it.protein,
                carbs = it.carbs,
                fat = it.fat,
                fiber = it.fiber,
                tip = it.tip,
                dateLabel = it.dateLabel,
                isSample = it.isSample
            )
        }
    }

    val weeklyChecks: Flow<Map<String, Boolean>> = dao.observeWeeklyChecks().map { list ->
        list.associate { it.dayName to it.isDone }
    }

    suspend fun addCustomFood(
        name: String,
        portion: String,
        calories: Int,
        category: String,
        protein: Double,
        carbs: Double,
        fat: Double
    ) {
        dao.insertCustomFood(
            CustomFoodEntity(
                id = "custom_${System.currentTimeMillis()}",
                name = name.trim(),
                portion = portion.trim(),
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat,
                category = category
            )
        )
    }

    suspend fun deleteCustomFood(id: String) {
        dao.deleteCustomFood(id)
    }

    suspend fun logFood(dateKey: String, food: FoodItem, slotKey: String) {
        dao.insertMealLog(
            MealLogEntity(
                dateKey = dateKey,
                foodId = food.id,
                name = food.name,
                portion = food.portion,
                calories = food.calories,
                protein = food.protein,
                carbs = food.carbs,
                fat = food.fat,
                slotKey = slotKey,
                timeText = DefaultData.currentTimeShort()
            )
        )
    }

    suspend fun deleteMealLog(id: Long) {
        dao.deleteMealLog(id)
    }

    suspend fun setWaterCount(dateKey: String, glasses: Int) {
        dao.upsertWaterLog(WaterLogEntity(dateKey = dateKey, glasses = glasses.coerceIn(0, 8)))
    }

    suspend fun setExerciseCheck(dateKey: String, exerciseId: String, isDone: Boolean) {
        dao.upsertExerciseCheck(ExerciseCheckEntity(dateKey, exerciseId, isDone))
    }

    suspend fun addCustomExercise(
        dateKey: String,
        name: String,
        durationMinutes: Int,
        calories: Int,
        recommendedTime: String
    ) {
        dao.upsertCustomExercise(
            CustomExerciseEntity(
                id = "cex_${System.currentTimeMillis()}",
                dateKey = dateKey,
                name = name.trim(),
                durationMinutes = durationMinutes,
                calories = calories,
                recommendedTime = recommendedTime.trim(),
                isDone = true
            )
        )
    }

    suspend fun toggleCustomExercise(id: String, isDone: Boolean) {
        dao.updateCustomExerciseDone(id, isDone)
    }

    suspend fun deleteCustomExercise(id: String) {
        dao.deleteCustomExercise(id)
    }

    suspend fun saveScanHistory(result: FoodAnalysisResult) {
        dao.insertScanHistory(
            ScanHistoryEntity(
                name = result.name,
                portion = result.portion,
                calories = result.calories,
                protein = result.protein,
                carbs = result.carbs,
                fat = result.fat,
                fiber = result.fiber,
                tip = result.tip,
                dateLabel = DefaultData.todayFormattedDate(),
                isSample = result.isSample
            )
        )
    }

    suspend fun clearScanHistory() {
        dao.clearScanHistory()
    }

    suspend fun toggleWeeklyCheck(dayName: String, isDone: Boolean) {
        dao.upsertWeeklyCheck(WeeklyCheckEntity(dayName = dayName, isDone = isDone))
    }

    suspend fun setTargetCalories(calories: Int) {
        preferencesManager.setTargetCalories(calories)
    }

    suspend fun setScheduleTimes(sahur: String, buka: String) {
        preferencesManager.setScheduleTimes(sahur, buka)
    }

    suspend fun setManualModeOverride(overrideFasting: Boolean?) {
        preferencesManager.setManualModeOverride(overrideFasting)
    }

    suspend fun clearTodayLogs(dateKey: String) {
        dao.clearMealLogsForDate(dateKey)
        dao.upsertWaterLog(WaterLogEntity(dateKey = dateKey, glasses = 0))
        dao.clearExerciseChecksForDate(dateKey)
        dao.clearCustomExercisesForDate(dateKey)
    }
}
