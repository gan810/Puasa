package com.example.data.model

data class FoodItem(
    val id: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val category: String,
    val isCustom: Boolean = false
)

data class MealSlot(
    val key: String,
    val label: String,
    val emoji: String,
    val description: String
)

data class MealLogEntry(
    val id: Long = 0,
    val dateKey: String,
    val foodId: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val slotKey: String,
    val timeText: String
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val durationMinutes: Int,
    val calories: Int,
    val recommendedTime: String,
    val description: String,
    val emoji: String,
    val isCustom: Boolean = false,
    val isCompleted: Boolean = false
)

data class FoodAnalysisResult(
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val tip: String,
    val isSample: Boolean = true
)

data class ScanHistoryItem(
    val id: Long = 0,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val tip: String,
    val dateLabel: String,
    val isSample: Boolean = true
)

data class AppPreferences(
    val targetCalories: Int = 1800,
    val sahurTime: String = "04:00",
    val bukaTime: String = "18:00",
    val manualModeOverride: Boolean? = null // null = auto (Senin/Kamis), true = fasting, false = normal
)
