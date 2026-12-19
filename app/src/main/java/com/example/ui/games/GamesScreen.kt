package com.example.ui.games

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.PracticeCatalog
import com.example.ui.components.ChispaSecondaryTopBar
import com.example.ui.theme.CorrectionSage
import com.example.ui.theme.CorrectionSageSoft
import com.example.ui.theme.RoastEmber
import com.example.ui.theme.RoastEmberSoft

@Composable
fun GamesScreen(
    languageCode: String,
    onBack: () -> Unit,
    onAwardXp: (Int) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Pairs, 1 = Sentence Order, 2 = Error Detective

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ChispaSecondaryTopBar(
                title = "Games",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Pairs") })
                FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Order") })
                FilterChip(selected = mode == 2, onClick = { mode = 2 }, label = { Text("Detective") })
            }
            Spacer(Modifier.height(14.dp))

            when (mode) {
                0 -> VocabPairsGame(languageCode, onAwardXp)
                1 -> SentenceOrderGame(languageCode, onAwardXp)
                else -> ErrorDetectiveGame(languageCode, onAwardXp)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun VocabPairsGame(languageCode: String, onAwardXp: (Int) -> Unit) {
    val pairs = remember(languageCode) { PracticeCatalog.vocabPairs(languageCode) }
    val shuffledTargets = remember(pairs) { pairs.map { it.target }.shuffled() }
    val shuffledTranslations = remember(pairs) { pairs.map { it.translation }.shuffled() }
    var selectedTarget by remember(pairs) { mutableStateOf<String?>(null) }
    var matchedTargets by remember(pairs) { mutableStateOf(setOf<String>()) }
    var wrongFlash by remember(pairs) { mutableStateOf<String?>(null) }

    val allMatched = matchedTargets.size == pairs.size

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Vocabulary Pairs", style = MaterialTheme.typography.titleLarge)
            Text(
                if (allMatched) "Clean sweep! Every pair matched." else "Match each word with its meaning.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shuffledTargets.forEach { word ->
                        val matched = word in matchedTargets
                        val selected = selectedTarget == word
                        Surface(
                            onClick = { if (!matched) { selectedTarget = word; wrongFlash = null } },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                matched -> CorrectionSageSoft
                                selected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (matched) CorrectionSage else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shuffledTranslations.forEach { meaning ->
                        val owner = pairs.first { it.translation == meaning }.target
                        val matched = owner in matchedTargets
                        val isWrong = wrongFlash == meaning
                        Surface(
                            onClick = {
                                if (!matched && selectedTarget != null) {
                                    if (selectedTarget == owner) {
                                        val next = matchedTargets + owner
                                        matchedTargets = next
                                        selectedTarget = null
                                        wrongFlash = null
                                        if (next.size == pairs.size) onAwardXp(20)
                                    } else {
                                        wrongFlash = meaning
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                matched -> CorrectionSageSoft
                                isWrong -> RoastEmberSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = meaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    matched -> CorrectionSage
                                    isWrong -> RoastEmber
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                            )
                        }
                    }
                }
            }

            if (allMatched) {
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { matchedTargets = emptySet(); selectedTarget = null },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Play Again")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceOrderGame(languageCode: String, onAwardXp: (Int) -> Unit) {
    val challenges = remember(languageCode) { PracticeCatalog.sentenceChallenges(languageCode) }
    var idx by remember(challenges) { mutableIntStateOf(0) }
    val challenge = challenges[idx % challenges.size]
    val bank = remember(challenge) { challenge.orderedWords.shuffled() }
    val picked = remember(challenge) { mutableStateListOf<String>() }
    var feedback by remember(challenge) { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Sentence Order · ${challenge.level}", style = MaterialTheme.typography.titleLarge)
            Text(challenge.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (picked.isEmpty()) "Tap words below in order…" else picked.joinToString(" "),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bank.forEach { word ->
                    val used = picked.count { it == word } >= bank.count { it == word }
                    OutlinedButton(
                        onClick = { if (!used) { picked.add(word); feedback = null } },
                        enabled = !used,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(word)
                    }
                }
            }

            feedback?.let { msg ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (msg.startsWith("Exact")) CorrectionSage else RoastEmber
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { picked.clear(); feedback = null },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reset")
                }
                Button(
                    onClick = {
                        if (picked.toList() == challenge.orderedWords) {
                            feedback = "Exact match! +15 XP."
                            onAwardXp(15)
                            idx += 1
                        } else {
                            feedback = "Not quite — try: ${challenge.orderedWords.joinToString(" ")}"
                        }
                    },
                    enabled = picked.size == challenge.orderedWords.size,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Check")
                }
            }
        }
    }
}

@Composable
private fun ErrorDetectiveGame(languageCode: String, onAwardXp: (Int) -> Unit) {
    val challenges = remember(languageCode) { PracticeCatalog.errorDetectiveChallenges(languageCode) }
    var idx by remember(challenges) { mutableIntStateOf(0) }
    val challenge = challenges[idx % challenges.size]
    var chosen by remember(challenge) { mutableStateOf<Int?>(null) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Error Detective · ${challenge.level}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = RoastEmberSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "“${challenge.brokenSentence}”",
                    style = MaterialTheme.typography.bodyLarge,
                    color = RoastEmber,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            challenge.options.forEachIndexed { optIdx, opt ->
                val isPicked = chosen == optIdx
                val isRight = optIdx == challenge.correctIndex
                Surface(
                    onClick = {
                        if (chosen == null) {
                            chosen = optIdx
                            if (isRight) onAwardXp(15)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        chosen != null && isRight -> CorrectionSageSoft
                        isPicked && !isRight -> RoastEmberSoft
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        opt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            chosen != null && isRight -> CorrectionSage
                            isPicked && !isRight -> RoastEmber
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            if (chosen != null) {
                Spacer(Modifier.height(8.dp))
                Text(challenge.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { idx += 1; chosen = null },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Next Case")
                }
            }
        }
    }
}
