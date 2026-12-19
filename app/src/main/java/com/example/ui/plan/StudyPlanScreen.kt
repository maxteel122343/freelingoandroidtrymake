package com.example.ui.plan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LanguageCatalog
import com.example.data.local.StudyPlanEntity
import com.example.ui.components.ChispaSecondaryTopBar
import com.example.ui.theme.CorrectionSage

@Composable
fun StudyPlanScreen(
    activeLanguageCode: String,
    plan: StudyPlanEntity,
    onBack: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onUpdateLevel: (String) -> Unit,
    onUpdateDuration: (Int) -> Unit,
    onToggleUnit: (String) -> Unit
) {
    val units = remember(plan.cefrLevel) { LanguageCatalog.unitsForLevel(plan.cefrLevel) }
    val completedSet = remember(plan.completedUnitsCsv) {
        plan.completedUnitsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val completedCount = units.count { it.id in completedSet }
    val progress = if (units.isEmpty()) 0f else completedCount.toFloat() / units.size.toFloat()
    var showPlacementQuiz by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ChispaSecondaryTopBar(
                title = "Languages & Plan",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Study Languages (Isolated Progress)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageCatalog.LANGUAGES.forEach { lang ->
                        FilterChip(
                            selected = lang.code == activeLanguageCode,
                            onClick = { onSelectLanguage(lang.code) },
                            label = { Text("${lang.shortCode} · ${lang.name}") },
                            modifier = Modifier.testTag("lang_chip_${lang.code}")
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CEFR Level", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = { showPlacementQuiz = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("placement_quiz_button")
                            ) {
                                Text("Placement Quiz")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LanguageCatalog.CEFR_LEVELS.forEach { level ->
                                FilterChip(
                                    selected = plan.cefrLevel == level,
                                    onClick = { onUpdateLevel(level) },
                                    label = { Text(level) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Schedule Duration", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LanguageCatalog.PLAN_DURATIONS_WEEKS.forEach { weeks ->
                                FilterChip(
                                    selected = plan.weeksDuration == weeks,
                                    onClick = { onUpdateDuration(weeks) },
                                    label = { Text("${weeks}w") }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "${plan.cefrLevel} Curriculum Progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "$completedCount / ${units.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface
                        )
                    }
                }
            }

            items(units, key = { it.id }) { unit ->
                val done = unit.id in completedSet
                Surface(
                    onClick = { onToggleUnit(unit.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (done) "Completed" else "Incomplete",
                            tint = if (done) CorrectionSage else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(unit.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                unit.competency,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${unit.durationMinutes}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showPlacementQuiz) {
        PlacementQuizDialog(
            onDismiss = { showPlacementQuiz = false },
            onComplete = { level ->
                onUpdateLevel(level)
                showPlacementQuiz = false
            }
        )
    }
}

@Composable
private fun PlacementQuizDialog(
    onDismiss: () -> Unit,
    onComplete: (String) -> Unit
) {
    val questions = LanguageCatalog.PLACEMENT_QUESTIONS
    var index by remember { mutableIntStateOf(0) }
    val results = remember { mutableStateListOf<Pair<String, Boolean>>() }

    val finished = index >= questions.size
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (finished) "Placement Result" else "Quick Check (${index + 1}/${questions.size})")
        },
        text = {
            if (finished) {
                val level = LanguageCatalog.scorePlacement(results)
                Text("Recommended starting level: $level. Chispa will calibrate your roast intensity and units to match.")
            } else {
                val q = questions[index]
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(q.prompt, style = MaterialTheme.typography.bodyMedium)
                    q.options.forEachIndexed { optIdx, option ->
                        OutlinedButton(
                            onClick = {
                                results.add(q.level to (optIdx == q.correctIndex))
                                index += 1
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(option, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (finished) {
                val level = LanguageCatalog.scorePlacement(results)
                Button(onClick = { onComplete(level) }) {
                    Text("Apply $level")
                }
            }
        },
        dismissButton = {
            if (!finished) {
                OutlinedButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
