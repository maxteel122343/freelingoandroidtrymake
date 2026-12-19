package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ChispaRepository
import com.example.data.LanguageCatalog
import com.example.data.SituationsCatalog
import com.example.data.SpeakingSituation
import com.example.data.ai.TutorAiRepository
import com.example.data.ai.TutorRequest
import com.example.data.local.ChispaPreferences
import com.example.data.local.ConversationTurnEntity
import com.example.data.local.FlashcardEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.RoastIntensity
import com.example.data.local.StudyPlanEntity
import com.example.data.speech.SpeechState
import com.example.data.speech.VoiceController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChispaViewModel(
    private val repository: ChispaRepository,
    private val tutorAi: TutorAiRepository,
    val voiceController: VoiceController
) : ViewModel() {

    val isSampleAiMode: Boolean = tutorAi.isSampleMode

    val preferences: StateFlow<ChispaPreferences> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChispaPreferences())

    val activeLanguageCode: StateFlow<String> = preferences
        .map { it.activeLanguageCode }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en-GB")

    val activePlan: StateFlow<StudyPlanEntity> = activeLanguageCode
        .flatMapLatest { code ->
            repository.observePlan(code).map { it ?: StudyPlanEntity(languageCode = code, cefrLevel = "A1") }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudyPlanEntity("en-GB", "B1"))

    val allPlans: StateFlow<List<StudyPlanEntity>> = repository.allPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val flashcards: StateFlow<List<FlashcardEntity>> = activeLanguageCode
        .flatMapLatest { code -> repository.observeFlashcards(code) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dueFlashcardCount: StateFlow<Int> = activeLanguageCode
        .flatMapLatest { code -> repository.observeDueFlashcardCount(code) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val memories: StateFlow<List<MemoryEntity>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val conversationTurns: StateFlow<List<ConversationTurnEntity>> = activeLanguageCode
        .flatMapLatest { code -> repository.observeTurns(code) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val latestTurn: StateFlow<ConversationTurnEntity?> = activeLanguageCode
        .flatMapLatest { code -> repository.observeLatestTurn(code) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val speechState: StateFlow<SpeechState> = voiceController.state
    val partialTranscript: StateFlow<String> = voiceController.partialTranscript
    val audioLevel: StateFlow<Float> = voiceController.audioLevel

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _activeSituation = MutableStateFlow<SpeakingSituation?>(null)
    val activeSituation: StateFlow<SpeakingSituation?> = _activeSituation.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectLanguage(code: String) {
        viewModelScope.launch {
            voiceController.stopSpeaking()
            repository.setActiveLanguage(code)
            _activeSituation.value = null
            showStatus("Switched to ${LanguageCatalog.byCode(code).name}")
        }
    }

    fun startSituation(situation: SpeakingSituation) {
        _activeSituation.value = situation
        val lang = LanguageCatalog.byCode(preferences.value.activeLanguageCode)
        showStatus("Role-play ready: ${situation.title}")
        if (preferences.value.autoSpeakResponses) {
            voiceController.speak("Alright, ${situation.title}. I'm your ${situation.role}. Go ahead!", lang.locale)
        }
    }

    fun clearSituation() {
        _activeSituation.value = null
    }

    fun startHoldToSpeak() {
        val prefs = preferences.value
        val lang = LanguageCatalog.byCode(prefs.activeLanguageCode)
        voiceController.startListening(
            locale = lang.locale,
            bargeIn = prefs.bargeInEnabled,
            onFinalResult = { transcript -> submitUtterance(transcript) }
        )
    }

    fun releaseHoldToSpeak() {
        voiceController.stopListening()
    }

    fun interruptSpeaking() {
        voiceController.stopSpeaking()
    }

    fun clearSpeechError() {
        voiceController.clearError()
    }

    fun submitUtterance(rawText: String) {
        val text = rawText.trim()
        if (text.isBlank()) return
        val prefs = preferences.value
        val plan = activePlan.value
        val lang = LanguageCatalog.byCode(prefs.activeLanguageCode)
        val situation = _activeSituation.value

        voiceController.stopSpeaking()
        _isThinking.value = true

        viewModelScope.launch {
            try {
                val mems = repository.getAllMemoriesNow()
                val reply = tutorAi.respond(
                    TutorRequest(
                        userUtterance = text,
                        languageCode = lang.code,
                        languageName = lang.name,
                        nativeLanguage = prefs.nativeLanguage,
                        cefrLevel = plan.cefrLevel,
                        roastIntensity = prefs.roastIntensity,
                        situation = situation,
                        memories = mems
                    )
                )
                repository.recordTurn(
                    ConversationTurnEntity(
                        languageCode = lang.code,
                        cefrLevel = plan.cefrLevel,
                        situationId = situation?.id,
                        userTranscript = text,
                        correction = reply.correction,
                        nativeNote = reply.nativeNote,
                        roast = reply.roast,
                        nextChallenge = reply.nextChallenge,
                        roastIntensityUsed = reply.intensityUsed,
                        isSampleResponse = reply.isSampleResponse
                    )
                )
                if (prefs.autoSpeakResponses) {
                    val spoken = "${reply.correction}. ${reply.roast} ${reply.nextChallenge}"
                    voiceController.speak(spoken, lang.locale)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showStatus(e.localizedMessage ?: "Couldn't generate reply right now.")
            } finally {
                _isThinking.value = false
            }
        }
    }

    fun speakText(text: String) {
        val lang = LanguageCatalog.byCode(preferences.value.activeLanguageCode)
        voiceController.speak(text, lang.locale)
    }

    fun saveCorrectionAsFlashcard(turn: ConversationTurnEntity) {
        viewModelScope.launch {
            val snippet = turn.correction.take(60)
            repository.addFlashcard(
                languageCode = turn.languageCode,
                word = snippet,
                definition = turn.nativeNote,
                exampleSentence = turn.correction,
                translation = turn.userTranscript,
                source = "voice_roast"
            )
            showStatus("Saved to flashcards")
        }
    }

    fun savePhraseAsFlashcard(text: String, meaning: String, languageCode: String) {
        viewModelScope.launch {
            repository.addFlashcard(
                languageCode = languageCode,
                word = text,
                definition = meaning,
                exampleSentence = text,
                translation = meaning,
                source = "phrasebook"
            )
            showStatus("Saved \"$text\" to flashcards")
        }
    }

    fun addFlashcard(word: String, translation: String, example: String) {
        if (word.isBlank() || translation.isBlank()) return
        viewModelScope.launch {
            repository.addFlashcard(
                languageCode = preferences.value.activeLanguageCode,
                word = word,
                definition = translation,
                exampleSentence = example,
                translation = translation,
                source = "manual"
            )
            showStatus("Flashcard added")
        }
    }

    fun reviewFlashcard(card: FlashcardEntity, quality: Int) {
        viewModelScope.launch {
            repository.reviewFlashcard(card, quality)
        }
    }

    fun deleteFlashcard(card: FlashcardEntity) {
        viewModelScope.launch {
            repository.deleteFlashcard(card)
        }
    }

    fun addMemory(category: String, content: String, scopeLanguage: Boolean = true) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val langCode = if (scopeLanguage) preferences.value.activeLanguageCode else "global"
            repository.addMemory(category, langCode, content)
            showStatus("Saved to Chispa's memory")
        }
    }

    fun deleteMemory(memory: MemoryEntity) {
        viewModelScope.launch {
            repository.deleteMemory(memory)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearTurns(preferences.value.activeLanguageCode)
            showStatus("History cleared")
        }
    }

    fun updatePlanLevel(level: String) {
        viewModelScope.launch {
            repository.updatePlan(preferences.value.activeLanguageCode, cefrLevel = level)
            showStatus("Level set to $level")
        }
    }

    fun updatePlanDuration(weeks: Int) {
        viewModelScope.launch {
            repository.updatePlan(preferences.value.activeLanguageCode, weeksDuration = weeks)
        }
    }

    fun toggleUnit(unitId: String) {
        viewModelScope.launch {
            val done = repository.toggleUnitCompleted(preferences.value.activeLanguageCode, unitId)
            if (done) showStatus("+25 XP · Unit completed")
        }
    }

    fun awardGameXp(points: Int) {
        viewModelScope.launch {
            repository.awardGameXp(preferences.value.activeLanguageCode, points)
            showStatus("+$points XP earned!")
        }
    }

    fun setRoastIntensity(intensity: RoastIntensity) {
        viewModelScope.launch { repository.setRoastIntensity(intensity) }
    }

    fun setNativeLanguage(name: String) {
        viewModelScope.launch { repository.setNativeLanguage(name) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSpeak(enabled) }
    }

    fun setBargeIn(enabled: Boolean) {
        viewModelScope.launch { repository.setBargeIn(enabled) }
    }

    fun showStatus(message: String) {
        _statusBanner.value = message
    }

    fun consumeStatus() {
        _statusBanner.value = null
    }

    class Factory(
        private val repository: ChispaRepository,
        private val tutorAi: TutorAiRepository,
        private val voiceController: VoiceController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChispaViewModel(repository, tutorAi, voiceController) as T
        }
    }
}
