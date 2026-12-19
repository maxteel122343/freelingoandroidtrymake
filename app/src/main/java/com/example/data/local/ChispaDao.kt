package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChispaDao {
    // Study plans (isolated per target language)
    @Query("SELECT * FROM study_plans ORDER BY updatedAt DESC")
    fun observeStudyPlans(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans WHERE languageCode = :languageCode LIMIT 1")
    fun observeStudyPlan(languageCode: String): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans WHERE languageCode = :languageCode LIMIT 1")
    suspend fun getStudyPlan(languageCode: String): StudyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyPlan(plan: StudyPlanEntity)

    // Flashcards (SM-2 spaced repetition per language)
    @Query("SELECT * FROM flashcards WHERE languageCode = :languageCode ORDER BY nextReviewEpochDay ASC, id DESC")
    fun observeFlashcards(languageCode: String): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards WHERE languageCode = :languageCode AND nextReviewEpochDay <= :todayEpochDay")
    fun observeDueFlashcardCount(languageCode: String, todayEpochDay: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM flashcards")
    suspend fun countAllFlashcards(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcard(card: FlashcardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(cards: List<FlashcardEntity>)

    @Update
    suspend fun updateFlashcard(card: FlashcardEntity)

    @Delete
    suspend fun deleteFlashcard(card: FlashcardEntity)

    // Memories (global per user; languageCode stores provenance only)
    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    fun observeAllMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    suspend fun getAllMemories(): List<MemoryEntity>

    @Query("SELECT COUNT(*) FROM memories")
    suspend fun countMemories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemories(memories: List<MemoryEntity>)

    @Update
    suspend fun updateMemory(memory: MemoryEntity)

    @Delete
    suspend fun deleteMemory(memory: MemoryEntity)

    // Conversation turns (isolated per language)
    @Query("SELECT * FROM conversation_turns WHERE languageCode = :languageCode ORDER BY createdAt DESC LIMIT 50")
    fun observeTurnsForLanguage(languageCode: String): Flow<List<ConversationTurnEntity>>

    @Query("SELECT * FROM conversation_turns WHERE languageCode = :languageCode ORDER BY createdAt DESC LIMIT 1")
    fun observeLatestTurn(languageCode: String): Flow<ConversationTurnEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTurn(turn: ConversationTurnEntity): Long

    @Query("DELETE FROM conversation_turns WHERE languageCode = :languageCode")
    suspend fun clearTurnsForLanguage(languageCode: String)
}
