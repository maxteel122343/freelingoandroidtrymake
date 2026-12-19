package com.example.ui.flashcards

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Sm2Scheduler
import com.example.data.local.FlashcardEntity
import com.example.ui.components.ChispaSecondaryTopBar
import com.example.ui.theme.ChallengeGold
import com.example.ui.theme.CorrectionSage
import com.example.ui.theme.RoastEmber

@Composable
fun FlashcardsScreen(
    languageName: String,
    cards: List<FlashcardEntity>,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onReview: (FlashcardEntity, Int) -> Unit,
    onAddCard: (String, String, String) -> Unit,
    onDeleteCard: (FlashcardEntity) -> Unit
) {
    val dueCards = remember(cards) { cards.filter { Sm2Scheduler.isDue(it) } }
    var isReviewing by remember { mutableStateOf(false) }
    var showAnswer by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val currentCard = dueCards.firstOrNull()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ChispaSecondaryTopBar(
                title = "Flashcards",
                onBack = {
                    if (isReviewing) {
                        isReviewing = false
                        showAnswer = false
                    } else {
                        onBack()
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isReviewing) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_flashcard_fab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_item)
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            if (isReviewing && currentCard != null) {
                Text(
                    text = "${dueCards.size} due · SM-2 Spaced Repetition",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Surface(
                    onClick = { showAnswer = !showAnswer },
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .testTag("flashcard_flip_surface")
                ) {
                    AnimatedContent(targetState = showAnswer, label = "card_flip") { revealed ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (revealed) "MEANING" else languageName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (revealed) currentCard.translation else currentCard.word,
                                style = MaterialTheme.typography.headlineLarge,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            if (revealed) {
                                Text(
                                    text = currentCard.definition,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                if (currentCard.exampleSentence.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "“${currentCard.exampleSentence}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Text(
                                    text = "Tap card to reveal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            IconButton(onClick = { onSpeak(currentCard.word) }) {
                                Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_play_audio),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (showAnswer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReviewButton("Again", RoastEmber, Modifier.weight(1f)) {
                            onReview(currentCard, 1); showAnswer = false
                        }
                        ReviewButton("Hard", ChallengeGold, Modifier.weight(1f)) {
                            onReview(currentCard, 3); showAnswer = false
                        }
                        ReviewButton("Good", CorrectionSage, Modifier.weight(1f)) {
                            onReview(currentCard, 4); showAnswer = false
                        }
                        ReviewButton("Easy", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) {
                            onReview(currentCard, 5); showAnswer = false
                        }
                    }
                } else {
                    Button(
                        onClick = { showAnswer = true },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text("Show Answer")
                    }
                }
            } else {
                // Overview + Deck List
                if (isReviewing && currentCard == null) {
                    isReviewing = false
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${dueCards.size} due today", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${cards.size} total in $languageName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { isReviewing = true; showAnswer = false },
                            enabled = dueCards.isNotEmpty(),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("start_review_button")
                        ) {
                            Text("Review")
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (cards.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_spark_empty),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(160.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No flashcards for $languageName yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(cards, key = { it.id }) { card ->
                            val isDue = Sm2Scheduler.isDue(card)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(card.word, style = MaterialTheme.typography.titleMedium)
                                            Spacer(Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (isDue) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = if (isDue) "DUE" else "${card.intervalDays}d",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isDue) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            card.translation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onSpeak(card.word) }) {
                                        Icon(
                                            Icons.Outlined.VolumeUp,
                                            contentDescription = stringResource(R.string.cd_play_audio),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCard(card) }) {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_item),
                                            modifier = Modifier.size(20.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFlashcardDialog(
            languageName = languageName,
            onDismiss = { showAddDialog = false },
            onAdd = { w, t, ex ->
                onAddCard(w, t, ex)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ReviewButton(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        modifier = modifier.height(48.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
private fun AddFlashcardDialog(
    languageName: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var word by remember { mutableStateOf("") }
    var translation by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Flashcard ($languageName)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    label = { Text("Word or phrase") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = translation,
                    onValueChange = { translation = it },
                    label = { Text("Meaning / translation") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text("Example sentence (optional)") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(word, translation, example) },
                enabled = word.isNotBlank() && translation.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
