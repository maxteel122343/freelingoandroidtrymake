package com.example.ui.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.LanguageCatalog
import com.example.data.SpeakingSituation
import com.example.data.local.ChispaPreferences
import com.example.data.local.ConversationTurnEntity
import com.example.data.local.StudyPlanEntity
import com.example.data.speech.SpeechState
import com.example.ui.components.ChispaMascotStage
import com.example.ui.components.MascotMood
import com.example.ui.components.SampleModePill
import com.example.ui.theme.ChallengeGold
import com.example.ui.theme.ChallengeGoldSoft
import com.example.ui.theme.CorrectionSage
import com.example.ui.theme.CorrectionSageSoft
import com.example.ui.theme.RoastEmber
import com.example.ui.theme.RoastEmberSoft

@Composable
fun VoiceHomeScreen(
    preferences: ChispaPreferences,
    plan: StudyPlanEntity,
    latestTurn: ConversationTurnEntity?,
    historyTurns: List<ConversationTurnEntity>,
    activeSituation: SpeakingSituation?,
    speechState: SpeechState,
    partialTranscript: String,
    audioLevel: Float,
    isThinking: Boolean,
    dueFlashcards: Int,
    isSampleAiMode: Boolean,
    onOpenHub: () -> Unit,
    onOpenLanguages: () -> Unit,
    onClearSituation: () -> Unit,
    onHoldStart: () -> Unit,
    onHoldRelease: () -> Unit,
    onInterruptSpeaking: () -> Unit,
    onClearSpeechError: () -> Unit,
    onSubmitTyped: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onSaveFlashcard: (ConversationTurnEntity) -> Unit,
    onLogMemory: (ConversationTurnEntity) -> Unit,
    onClearHistory: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val language = remember(preferences.activeLanguageCode) {
        LanguageCatalog.byCode(preferences.activeLanguageCode)
    }

    var isPressed by remember { mutableStateOf(false) }
    var showTypeSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onHoldStart()
        } else {
            showTypeSheet = true
        }
    }

    val mascotMood = when {
        speechState is SpeechState.Listening -> MascotMood.LISTENING
        isThinking -> MascotMood.THINKING
        speechState is SpeechState.Speaking -> MascotMood.SPEAKING
        latestTurn != null -> MascotMood.ROASTING
        else -> MascotMood.IDLE
    }

    val statusCaption = when {
        speechState is SpeechState.Listening -> if (partialTranscript.isNotBlank()) "“$partialTranscript”" else stringResource(R.string.listening)
        isThinking -> stringResource(R.string.thinking)
        speechState is SpeechState.Speaking -> stringResource(R.string.speaking)
        speechState is SpeechState.Error -> speechState.message
        latestTurn == null -> language.sampleGreeting
        else -> ""
    }

    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed || speechState is SpeechState.Listening) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "hold_button_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ultra-minimal top bar: Language/CEFR pill on left, streak + hub button on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onOpenLanguages,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("language_level_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = language.shortCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = plan.cefrLevel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .semantics { contentDescription = "${preferences.streakDays} day streak, ${preferences.totalXp} XP" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${preferences.streakDays}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = onOpenHub,
                        modifier = Modifier.testTag("open_hub_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = stringResource(R.string.cd_open_hub),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (dueFlashcards > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(9.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {}
                    }
                }
            }
        }

        // Scrollable ultra-airy center stage so smaller phones never clip the reply card
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isSampleAiMode) {
                SampleModePill()
                Spacer(Modifier.height(10.dp))
            }

            AnimatedVisibility(visible = activeSituation != null) {
                activeSituation?.let { situation ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = situation.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 220.dp)
                            )
                            IconButton(onClick = onClearSituation) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_roleplay),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            ChispaMascotStage(
                mood = mascotMood,
                audioLevel = audioLevel
            )

            AnimatedVisibility(
                visible = statusCaption.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = statusCaption,
                    style = if (speechState is SpeechState.Error) {
                        MaterialTheme.typography.bodySmall
                    } else {
                        MaterialTheme.typography.bodyLarge
                    },
                    color = if (speechState is SpeechState.Error) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Latest Correction + Roast + Challenge card
            AnimatedVisibility(
                visible = latestTurn != null && !isThinking,
                enter = fadeIn() + slideInVertically { it / 5 },
                exit = fadeOut()
            ) {
                latestTurn?.let { turn ->
                    RoastReplyCard(
                        turn = turn,
                        onSpeak = {
                            onSpeakText("${turn.correction}. ${turn.roast} ${turn.nextChallenge}")
                        },
                        onSaveCard = { onSaveFlashcard(turn) },
                        onSaveMemory = { onLogMemory(turn) }
                    )
                }
            }

            if (latestTurn == null && !isThinking) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Chispa",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(16.dp))
        }

        // Tactile bottom controls: Type (left) — Big Hold to Speak (center) — History (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Surface(
                onClick = {
                    onClearSpeechError()
                    showTypeSheet = true
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("type_message_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Keyboard,
                        contentDescription = stringResource(R.string.cd_open_type),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            val micLabel = when {
                speechState is SpeechState.Listening -> stringResource(R.string.listening)
                speechState is SpeechState.Speaking -> stringResource(R.string.tap_to_stop)
                else -> stringResource(R.string.hold_to_speak)
            }
            val holdCd = stringResource(R.string.cd_mic_button)

            Surface(
                shape = RoundedCornerShape(50),
                color = if (speechState is SpeechState.Listening) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
                shadowElevation = if (isPressed || speechState is SpeechState.Listening) 10.dp else 4.dp,
                modifier = Modifier
                    .scale(buttonScale)
                    .height(72.dp)
                    .widthIn(min = 200.dp)
                    .semantics {
                        contentDescription = holdCd
                        role = Role.Button
                    }
                    .testTag("hold_to_speak_button")
                    .pointerInput(speechState is SpeechState.Speaking, preferences.activeLanguageCode) {
                        detectTapGestures(
                            onPress = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (speechState is SpeechState.Speaking) {
                                    onInterruptSpeaking()
                                    if (!preferences.bargeInEnabled) {
                                        return@detectTapGestures
                                    }
                                }
                                isPressed = true
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    onClearSpeechError()
                                    onHoldStart()
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                                tryAwaitRelease()
                                isPressed = false
                                onHoldRelease()
                            }
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (speechState is SpeechState.Speaking) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = micLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Surface(
                onClick = { showHistorySheet = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .size(56.dp)
                    .testTag("history_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = stringResource(R.string.cd_open_history),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    if (showTypeSheet) {
        TypeUtteranceSheet(
            languageCode = language.code,
            languageName = language.name,
            onDismiss = { showTypeSheet = false },
            onSubmit = { text ->
                showTypeSheet = false
                onSubmitTyped(text)
            }
        )
    }

    if (showHistorySheet) {
        HistoryBottomSheet(
            turns = historyTurns,
            onDismiss = { showHistorySheet = false },
            onReplay = { turn -> onSpeakText(turn.correction) },
            onClearAll = {
                onClearHistory()
                showHistorySheet = false
            }
        )
    }
}

@Composable
private fun RoastReplyCard(
    turn: ConversationTurnEntity,
    onSpeak: () -> Unit,
    onSaveCard: () -> Unit,
    onSaveMemory: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("roast_reply_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "“${turn.userTranscript}”",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = RoastEmberSoft
                ) {
                    Text(
                        text = turn.roastIntensityUsed.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = RoastEmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // 1. Correction
            FeedbackBeat(
                label = "CORRECTION",
                labelColor = CorrectionSage,
                containerColor = CorrectionSageSoft,
                body = turn.correction,
                caption = turn.nativeNote
            )

            Spacer(Modifier.height(10.dp))

            // 2. Roast
            FeedbackBeat(
                label = "ROAST",
                labelColor = RoastEmber,
                containerColor = RoastEmberSoft,
                body = turn.roast,
                caption = null
            )

            Spacer(Modifier.height(10.dp))

            // 3. Next Challenge
            FeedbackBeat(
                label = "NEXT CHALLENGE",
                labelColor = ChallengeGold,
                containerColor = ChallengeGoldSoft,
                body = turn.nextChallenge,
                caption = null
            )

            Spacer(Modifier.height(6.dp))

            // Quiet action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.testTag("reply_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeUp,
                        contentDescription = stringResource(R.string.cd_play_audio),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onSaveCard,
                    modifier = Modifier.testTag("reply_save_card_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkAdd,
                        contentDescription = stringResource(R.string.cd_save_flashcard),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onSaveMemory,
                    modifier = Modifier.testTag("reply_log_memory_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Psychology,
                        contentDescription = stringResource(R.string.cd_log_memory),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackBeat(
    label: String,
    labelColor: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
    body: String,
    caption: String?
) {
    Column {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = containerColor
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (!caption.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
