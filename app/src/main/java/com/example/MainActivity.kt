package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.LanguageCatalog
import com.example.ui.ChispaViewModel
import com.example.ui.flashcards.FlashcardsScreen
import com.example.ui.games.GamesScreen
import com.example.ui.grammar.GrammarPhrasebookScreen
import com.example.ui.hub.PracticeHubScreen
import com.example.ui.memory.MemorySettingsScreen
import com.example.ui.plan.StudyPlanScreen
import com.example.ui.situations.SituationsScreen
import com.example.ui.theme.ChispaTheme
import com.example.ui.voice.VoiceHomeScreen

private object Routes {
    const val VOICE = "voice"
    const val HUB = "hub"
    const val FLASHCARDS = "flashcards"
    const val SITUATIONS = "situations"
    const val STUDY_PLAN = "study_plan"
    const val GRAMMAR = "grammar"
    const val GAMES = "games"
    const val MEMORY = "memory"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ChispaApp
        setContent {
            ChispaTheme {
                val vm: ChispaViewModel = viewModel(
                    factory = ChispaViewModel.Factory(
                        repository = app.repository,
                        tutorAi = app.tutorAi,
                        voiceController = app.voiceController
                    )
                )
                ChispaNavApp(vm)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            (application as ChispaApp).voiceController.release()
        }
    }
}

@Composable
private fun ChispaNavApp(vm: ChispaViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by vm.preferences.collectAsStateWithLifecycle()
    val plan by vm.activePlan.collectAsStateWithLifecycle()
    val latestTurn by vm.latestTurn.collectAsStateWithLifecycle()
    val turns by vm.conversationTurns.collectAsStateWithLifecycle()
    val activeSituation by vm.activeSituation.collectAsStateWithLifecycle()
    val speechState by vm.speechState.collectAsStateWithLifecycle()
    val partialTranscript by vm.partialTranscript.collectAsStateWithLifecycle()
    val audioLevel by vm.audioLevel.collectAsStateWithLifecycle()
    val isThinking by vm.isThinking.collectAsStateWithLifecycle()
    val flashcards by vm.flashcards.collectAsStateWithLifecycle()
    val dueFlashcards by vm.dueFlashcardCount.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            vm.consumeStatus()
        }
    }

    val language = remember(preferences.activeLanguageCode) {
        LanguageCatalog.byCode(preferences.activeLanguageCode)
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            )
        }
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.VOICE
            ) {
                composable(Routes.VOICE) {
                    VoiceHomeScreen(
                        preferences = preferences,
                        plan = plan,
                        latestTurn = latestTurn,
                        historyTurns = turns,
                        activeSituation = activeSituation,
                        speechState = speechState,
                        partialTranscript = partialTranscript,
                        audioLevel = audioLevel,
                        isThinking = isThinking,
                        dueFlashcards = dueFlashcards,
                        isSampleAiMode = vm.isSampleAiMode,
                        onOpenHub = { navController.navigate(Routes.HUB) },
                        onOpenLanguages = { navController.navigate(Routes.STUDY_PLAN) },
                        onClearSituation = { vm.clearSituation() },
                        onHoldStart = { vm.startHoldToSpeak() },
                        onHoldRelease = { vm.releaseHoldToSpeak() },
                        onInterruptSpeaking = { vm.interruptSpeaking() },
                        onClearSpeechError = { vm.clearSpeechError() },
                        onSubmitTyped = { vm.submitUtterance(it) },
                        onSpeakText = { vm.speakText(it) },
                        onSaveFlashcard = { vm.saveCorrectionAsFlashcard(it) },
                        onLogMemory = { turn ->
                            vm.addMemory(
                                category = "ERROR",
                                content = "Said \"${turn.userTranscript}\" → prefer \"${turn.correction}\""
                            )
                        },
                        onClearHistory = { vm.clearHistory() }
                    )
                }

                composable(Routes.HUB) {
                    PracticeHubScreen(
                        preferences = preferences,
                        plan = plan,
                        dueFlashcards = dueFlashcards,
                        memoryCount = memories.size,
                        onBack = { navController.popBackStack() },
                        onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) },
                        onOpenSituations = { navController.navigate(Routes.SITUATIONS) },
                        onOpenStudyPlan = { navController.navigate(Routes.STUDY_PLAN) },
                        onOpenGrammar = { navController.navigate(Routes.GRAMMAR) },
                        onOpenGames = { navController.navigate(Routes.GAMES) },
                        onOpenMemory = { navController.navigate(Routes.MEMORY) }
                    )
                }

                composable(Routes.FLASHCARDS) {
                    FlashcardsScreen(
                        languageName = language.name,
                        cards = flashcards,
                        onBack = { navController.popBackStack() },
                        onSpeak = { vm.speakText(it) },
                        onReview = { card, quality -> vm.reviewFlashcard(card, quality) },
                        onAddCard = { w, t, ex -> vm.addFlashcard(w, t, ex) },
                        onDeleteCard = { vm.deleteFlashcard(it) }
                    )
                }

                composable(Routes.SITUATIONS) {
                    SituationsScreen(
                        onBack = { navController.popBackStack() },
                        onSelectSituation = { situation ->
                            vm.startSituation(situation)
                            navController.popBackStack(Routes.VOICE, inclusive = false)
                        }
                    )
                }

                composable(Routes.STUDY_PLAN) {
                    StudyPlanScreen(
                        activeLanguageCode = preferences.activeLanguageCode,
                        plan = plan,
                        onBack = { navController.popBackStack() },
                        onSelectLanguage = { vm.selectLanguage(it) },
                        onUpdateLevel = { vm.updatePlanLevel(it) },
                        onUpdateDuration = { vm.updatePlanDuration(it) },
                        onToggleUnit = { vm.toggleUnit(it) }
                    )
                }

                composable(Routes.GRAMMAR) {
                    GrammarPhrasebookScreen(
                        languageCode = preferences.activeLanguageCode,
                        onBack = { navController.popBackStack() },
                        onSpeak = { vm.speakText(it) },
                        onSavePhrase = { text, meaning ->
                            vm.savePhraseAsFlashcard(text, meaning, preferences.activeLanguageCode)
                        }
                    )
                }

                composable(Routes.GAMES) {
                    GamesScreen(
                        languageCode = preferences.activeLanguageCode,
                        onBack = { navController.popBackStack() },
                        onAwardXp = { vm.awardGameXp(it) }
                    )
                }

                composable(Routes.MEMORY) {
                    MemorySettingsScreen(
                        preferences = preferences,
                        memories = memories,
                        onBack = { navController.popBackStack() },
                        onSetRoastIntensity = { vm.setRoastIntensity(it) },
                        onSetNativeLanguage = { vm.setNativeLanguage(it) },
                        onSetAutoSpeak = { vm.setAutoSpeak(it) },
                        onSetBargeIn = { vm.setBargeIn(it) },
                        onAddMemory = { cat, content, scopeLang ->
                            vm.addMemory(cat, content, scopeLang)
                        },
                        onDeleteMemory = { vm.deleteMemory(it) }
                    )
                }
            }
        }
    }
}
