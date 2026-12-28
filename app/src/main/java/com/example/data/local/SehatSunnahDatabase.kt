package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CustomFoodEntity::class,
        MealLogEntity::class,
        WaterLogEntity::class,
        ExerciseCheckEntity::class,
        CustomExerciseEntity::class,
        ScanHistoryEntity::class,
        WeeklyCheckEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SehatSunnahDatabase : RoomDatabase() {
    abstract fun dao(): SehatSunnahDao

    companion object {
        @Volatile
        private var INSTANCE: SehatSunnahDatabase? = null

        fun getInstance(context: Context): SehatSunnahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SehatSunnahDatabase::class.java,
                    "sehatsunnah.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
