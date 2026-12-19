package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_plans")
data class StudyPlanEntity(
    @PrimaryKey val languageCode: String,
    val cefrLevel: String,
    val weeksDuration: Int = 8,
    val dailyGoalXp: Int = 40,
    val completedUnitsCsv: String = "",
    val xpEarned: Int = 0,
    val lessonsCompleted: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageCode: String,
    val word: String,
    val definition: String,
    val exampleSentence: String,
    val translation: String,
    val source: String = "manual",
    val repetitions: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val nextReviewEpochDay: Long = java.time.LocalDate.now().toEpochDay(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "ERROR", "TOPIC", "NOTE"
    val languageCode: String, // provenance language or "global"
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversation_turns")
data class ConversationTurnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageCode: String,
    val cefrLevel: String,
    val situationId: String? = null,
    val userTranscript: String,
    val correction: String,
    val nativeNote: String,
    val roast: String,
    val nextChallenge: String,
    val roastIntensityUsed: String,
    val isSampleResponse: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
