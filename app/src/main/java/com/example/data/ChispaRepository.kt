package com.example.data

import com.example.data.local.ChispaDao
import com.example.data.local.ChispaPreferences
import com.example.data.local.ConversationTurnEntity
import com.example.data.local.FlashcardEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RoastIntensity
import com.example.data.local.StudyPlanEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class ChispaRepository(
    private val dao: ChispaDao,
    private val prefsRepo: PreferencesRepository
) {
    val preferences: Flow<ChispaPreferences> = prefsRepo.preferences
    val allPlans: Flow<List<StudyPlanEntity>> = dao.observeStudyPlans()
    val allMemories: Flow<List<MemoryEntity>> = dao.observeAllMemories()

    fun observePlan(languageCode: String): Flow<StudyPlanEntity?> = dao.observeStudyPlan(languageCode)
    fun observeFlashcards(languageCode: String): Flow<List<FlashcardEntity>> = dao.observeFlashcards(languageCode)
    fun observeDueFlashcardCount(languageCode: String): Flow<Int> =
        dao.observeDueFlashcardCount(languageCode, LocalDate.now().toEpochDay())
    fun observeTurns(languageCode: String): Flow<List<ConversationTurnEntity>> =
        dao.observeTurnsForLanguage(languageCode)
    fun observeLatestTurn(languageCode: String): Flow<ConversationTurnEntity?> =
        dao.observeLatestTurn(languageCode)

    suspend fun ensureSeeded() {
        if (dao.getStudyPlan("en-GB") == null) {
            dao.upsertStudyPlan(StudyPlanEntity(languageCode = "en-GB", cefrLevel = "B1", weeksDuration = 8))
        }
        if (dao.getStudyPlan("es-ES") == null) {
            dao.upsertStudyPlan(StudyPlanEntity(languageCode = "es-ES", cefrLevel = "A1", weeksDuration = 8))
        }
        if (dao.countAllFlashcards() == 0) {
            dao.insertFlashcards(PracticeCatalog.starterFlashcards())
        }
        if (dao.countMemories() == 0) {
            dao.insertMemories(PracticeCatalog.starterMemories())
        }
    }

    suspend fun ensurePlanForLanguage(languageCode: String): StudyPlanEntity {
        val existing = dao.getStudyPlan(languageCode)
        if (existing != null) return existing
        val created = StudyPlanEntity(languageCode = languageCode, cefrLevel = "A1", weeksDuration = 8)
        dao.upsertStudyPlan(created)
        return created
    }

    suspend fun setActiveLanguage(code: String) {
        ensurePlanForLanguage(code)
        prefsRepo.setActiveLanguage(code)
    }

    suspend fun updatePlan(
        languageCode: String,
        cefrLevel: String? = null,
        weeksDuration: Int? = null,
        dailyGoalXp: Int? = null
    ) {
        val current = ensurePlanForLanguage(languageCode)
        dao.upsertStudyPlan(
            current.copy(
                cefrLevel = cefrLevel ?: current.cefrLevel,
                weeksDuration = weeksDuration ?: current.weeksDuration,
                dailyGoalXp = dailyGoalXp ?: current.dailyGoalXp,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleUnitCompleted(languageCode: String, unitId: String): Boolean {
        val current = ensurePlanForLanguage(languageCode)
        val completed = current.completedUnitsCsv
            .split(",")
            .filter { it.isNotBlank() }
            .toMutableSet()
        val nowCompleted = if (completed.contains(unitId)) {
            completed.remove(unitId)
            false
        } else {
            completed.add(unitId)
            true
        }
        dao.upsertStudyPlan(
            current.copy(
                completedUnitsCsv = completed.joinToString(","),
                xpEarned = if (nowCompleted) current.xpEarned + 25 else current.xpEarned,
                lessonsCompleted = if (nowCompleted) current.lessonsCompleted + 1 else current.lessonsCompleted,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (nowCompleted) {
            prefsRepo.awardXp(25)
        }
        return nowCompleted
    }

    suspend fun recordTurn(turn: ConversationTurnEntity) {
        dao.insertTurn(turn)
        val plan = ensurePlanForLanguage(turn.languageCode)
        dao.upsertStudyPlan(plan.copy(xpEarned = plan.xpEarned + 15, updatedAt = System.currentTimeMillis()))
        prefsRepo.awardXp(15)
    }

    suspend fun clearTurns(languageCode: String) = dao.clearTurnsForLanguage(languageCode)

    suspend fun addFlashcard(
        languageCode: String,
        word: String,
        definition: String,
        exampleSentence: String,
        translation: String,
        source: String = "manual"
    ) {
        dao.insertFlashcard(
            FlashcardEntity(
                languageCode = languageCode,
                word = word.trim(),
                definition = definition.trim().ifEmpty { translation.trim() },
                exampleSentence = exampleSentence.trim(),
                translation = translation.trim(),
                source = source
            )
        )
    }

    suspend fun reviewFlashcard(card: FlashcardEntity, quality: Int) {
        val updated = Sm2Scheduler.update(card, quality)
        dao.updateFlashcard(updated)
        if (quality >= 3) {
            prefsRepo.awardXp(8)
        }
    }

    suspend fun deleteFlashcard(card: FlashcardEntity) = dao.deleteFlashcard(card)

    suspend fun getAllMemoriesNow(): List<MemoryEntity> = dao.getAllMemories()

    suspend fun addMemory(category: String, languageCode: String, content: String) {
        if (content.isBlank()) return
        dao.insertMemory(
            MemoryEntity(
                category = category,
                languageCode = languageCode,
                content = content.trim()
            )
        )
    }

    suspend fun deleteMemory(memory: MemoryEntity) = dao.deleteMemory(memory)

    suspend fun setNativeLanguage(name: String) = prefsRepo.setNativeLanguage(name)
    suspend fun setLearnerName(name: String) = prefsRepo.setLearnerName(name)
    suspend fun setRoastIntensity(intensity: RoastIntensity) = prefsRepo.setRoastIntensity(intensity)
    suspend fun setAutoSpeak(enabled: Boolean) = prefsRepo.setAutoSpeak(enabled)
    suspend fun setBargeIn(enabled: Boolean) = prefsRepo.setBargeIn(enabled)
    suspend fun markIntroCompleted() = prefsRepo.markIntroCompleted()
    suspend fun awardGameXp(languageCode: String, points: Int) {
        val plan = ensurePlanForLanguage(languageCode)
        dao.upsertStudyPlan(plan.copy(xpEarned = plan.xpEarned + points, updatedAt = System.currentTimeMillis()))
        prefsRepo.awardXp(points)
    }
}
