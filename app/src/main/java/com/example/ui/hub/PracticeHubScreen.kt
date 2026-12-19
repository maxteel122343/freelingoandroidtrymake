package com.example.ui.hub

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.LanguageCatalog
import com.example.data.local.ChispaPreferences
import com.example.data.local.StudyPlanEntity
import com.example.ui.components.ChispaSecondaryTopBar
import com.example.ui.theme.ChallengeGold
import com.example.ui.theme.ChallengeGoldSoft
import com.example.ui.theme.ChispaOrange
import com.example.ui.theme.ChispaOrangeSoft
import com.example.ui.theme.CorrectionSage
import com.example.ui.theme.CorrectionSageSoft
import com.example.ui.theme.RoastEmber
import com.example.ui.theme.RoastEmberSoft

private data class HubTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val container: Color,
    val badge: String? = null,
    val onClick: () -> Unit
)

@Composable
fun PracticeHubScreen(
    preferences: ChispaPreferences,
    plan: StudyPlanEntity,
    dueFlashcards: Int,
    memoryCount: Int,
    onBack: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenSituations: () -> Unit,
    onOpenStudyPlan: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenMemory: () -> Unit
) {
    val language = LanguageCatalog.byCode(preferences.activeLanguageCode)
    val tiles = listOf(
        HubTile(
            id = "hub_flashcards",
            title = "Flashcards",
            subtitle = "SM-2 review deck",
            icon = Icons.Rounded.Style,
            tint = ChispaOrange,
            container = ChispaOrangeSoft,
            badge = if (dueFlashcards > 0) "$dueFlashcards due" else null,
            onClick = onOpenFlashcards
        ),
        HubTile(
            id = "hub_situations",
            title = "Situations",
            subtitle = "50 voice role-plays",
            icon = Icons.Rounded.Forum,
            tint = ChallengeGold,
            container = ChallengeGoldSoft,
            onClick = onOpenSituations
        ),
        HubTile(
            id = "hub_plan",
            title = "Study Plan",
            subtitle = "${language.shortCode} · ${plan.cefrLevel} · ${plan.weeksDuration}w",
            icon = Icons.Rounded.CalendarMonth,
            tint = CorrectionSage,
            container = CorrectionSageSoft,
            onClick = onOpenStudyPlan
        ),
        HubTile(
            id = "hub_grammar",
            title = "Reference",
            subtitle = "Grammar & phrases",
            icon = Icons.Rounded.AutoStories,
            tint = ChispaOrange,
            container = ChispaOrangeSoft,
            onClick = onOpenGrammar
        ),
        HubTile(
            id = "hub_games",
            title = "Games",
            subtitle = "Pairs, order & errors",
            icon = Icons.Rounded.Extension,
            tint = RoastEmber,
            container = RoastEmberSoft,
            onClick = onOpenGames
        ),
        HubTile(
            id = "hub_memory",
            title = "Memory & Roast",
            subtitle = "$memoryCount saved notes",
            icon = Icons.Rounded.Psychology,
            tint = CorrectionSage,
            container = CorrectionSageSoft,
            onClick = onOpenMemory
        )
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ChispaSecondaryTopBar(
                title = "Practice",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = language.name,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Level ${plan.cefrLevel} · ${preferences.roastIntensity.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${preferences.totalXp} XP",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${preferences.streakDays}d streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(tiles, key = { it.id }) { tile ->
                Surface(
                    onClick = tile.onClick,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(148.dp)
                        .testTag(tile.id)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = tile.container
                            ) {
                                Icon(
                                    imageVector = tile.icon,
                                    contentDescription = null,
                                    tint = tile.tint,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            if (tile.badge != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = tile.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
