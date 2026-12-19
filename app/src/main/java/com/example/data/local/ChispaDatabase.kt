package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudyPlanEntity::class,
        FlashcardEntity::class,
        MemoryEntity::class,
        ConversationTurnEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChispaDatabase : RoomDatabase() {
    abstract fun chispaDao(): ChispaDao

    companion object {
        @Volatile
        private var INSTANCE: ChispaDatabase? = null

        fun getInstance(context: Context): ChispaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChispaDatabase::class.java,
                    "chispa_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
