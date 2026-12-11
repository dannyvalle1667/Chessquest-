package com.example.ui.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChessCurriculum
import com.example.data.ChessPuzzles
import com.example.data.LevelGateMatches
import com.example.data.ProgressionRules
import com.example.data.PuzzleDifficulty
import com.example.data.SkillTier
import com.example.data.local.DailyCompletion
import com.example.data.local.GateProgress
import com.example.data.local.LessonProgress
import com.example.data.local.MatchOutcome
import com.example.data.local.MatchRecord
import com.example.data.local.PuzzleProgress
import com.example.data.local.UserProfile

@Composable
fun ProgressScreen(
    profile: UserProfile?,
    lessonProgress: Map<String, LessonProgress>,
    puzzleProgress: Map<String, PuzzleProgress>,
    dailyCompletions: Map<String, DailyCompletion>,
    gateProgress: Map<String, GateProgress>,
    matchHistory: List<MatchRecord>,
    modifier: Modifier = Modifier
) {
    val xp = profile?.xp ?: 0L
    val tier = profile?.resolvedTier() ?: SkillTier.NOVICE
    val nextXpTarget = when {
        xp < 120L -> 120L
        xp < 300L -> 300L
        xp < 550L -> 550L
        xp < 900L -> 900L
        else -> 900L
    }
    val lessonStars = lessonProgress.values.sumOf { it.stars }
    val maxLessonStars = ChessCurriculum.lessons.size * 3L
    val puzzleStars = puzzleProgress.values.sumOf { it.stars }
    val maxPuzzleStars = ChessPuzzles.puzzles.size * 3L
    val dailyCount = dailyCompletions.values.count { it.solved }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Rank & XP Progress Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tier.badgeTitle,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (xp >= 900L) "$xp XP • Top Rank Reached!" else "$xp / $nextXpTarget XP to next rank",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (xp.toFloat() / nextXpTarget.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                }
            }
        }

        // Overall Mastery Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProgressMiniTile(
                    icon = Icons.Rounded.Star,
                    tint = MaterialTheme.colorScheme.tertiary,
                    title = "Total Stars",
                    value = "${lessonStars + puzzleStars} / ${maxLessonStars + maxPuzzleStars}",
                    modifier = Modifier.weight(1f)
                )
                ProgressMiniTile(
                    icon = Icons.Rounded.CalendarToday,
                    tint = MaterialTheme.colorScheme.secondary,
                    title = "Daily Solved",
                    value = "$dailyCount",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Level-by-Level Curriculum Mastery
        item {
            Text(
                text = "Level Mastery (1–5)",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            )
        }

        items(SkillTier.entries, key = { it.name }) { skillTier ->
            val levelNum = ProgressionRules.levelNumberForTier(skillTier)
            val tierLessons = ChessCurriculum.lessons.filter { it.tier == skillTier }
            val completedInTier = tierLessons.count { lessonProgress[it.id]?.completed == true }
            val starsInTier = tierLessons.sumOf { lessonProgress[it.id]?.stars ?: 0L }
            val levelUnlocked = ProgressionRules.isLevelUnlocked(levelNum, lessonProgress, gateProgress)
            val gate = LevelGateMatches.gateForLevel(levelNum)
            val gatePassed = gate != null && gateProgress[gate.gateId]?.passed == true

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    completedInTier == tierLessons.size && (gate == null || gatePassed) -> Icons.Rounded.CheckCircle
                                    levelUnlocked -> Icons.Rounded.School
                                    else -> Icons.Rounded.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    completedInTier == tierLessons.size && (gate == null || gatePassed) -> MaterialTheme.colorScheme.secondary
                                    levelUnlocked -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Level $levelNum • ${skillTier.badgeTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$starsInTier / ${tierLessons.size * 3} ★",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = {
                            if (tierLessons.isEmpty()) 0f
                            else (completedInTier.toFloat() / tierLessons.size.toFloat()).coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$completedInTier of ${tierLessons.size} chapters completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (gate != null) {
                            Text(
                                text = if (gatePassed) "Graduation Passed" else "Gate Match Pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (gatePassed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Puzzle Difficulty Breakdown
        item {
            Text(
                text = "Puzzle Progress by Difficulty",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(top = 4.dp)
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PuzzleDifficulty.entries.forEach { diff ->
                        val pool = ChessPuzzles.puzzles.filter { it.difficulty == diff }
                        val solved = pool.count { puzzleProgress[it.id]?.solved == true }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Extension,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(diff.label, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = "$solved / ${pool.size} solved",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // AI Win Summary
        item {
            val wins = matchHistory.count { it.resolvedOutcome() == MatchOutcome.WIN }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("AI Match Record", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "${profile?.aiWins ?: wins.toLong()} victories across ${profile?.aiGamesPlayed ?: matchHistory.size.toLong()} matches",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMiniTile(
    icon: ImageVector,
    tint: Color,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
