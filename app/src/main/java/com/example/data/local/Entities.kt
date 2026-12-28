package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_foods")
data class CustomFoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val foodId: String,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val slotKey: String,
    val timeText: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val dateKey: String,
    val glasses: Int
)

@Entity(tableName = "exercise_checks", primaryKeys = ["dateKey", "exerciseId"])
data class ExerciseCheckEntity(
    val dateKey: String,
    val exerciseId: String,
    val isDone: Boolean
)

@Entity(tableName = "custom_exercises")
data class CustomExerciseEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val name: String,
    val durationMinutes: Int,
    val calories: Int,
    val recommendedTime: String,
    val isDone: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val portion: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double,
    val tip: String,
    val dateLabel: String,
    val isSample: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_checks")
data class WeeklyCheckEntity(
    @PrimaryKey val dayName: String,
    val isDone: Boolean
)
