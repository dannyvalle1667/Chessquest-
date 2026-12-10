package com.example.ui.puzzles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChessPuzzle
import com.example.data.ChessPuzzles
import com.example.data.DailyScenario
import com.example.data.PuzzleDifficulty
import com.example.data.firebase.DailyCompletion
import com.example.data.firebase.GateProgress
import com.example.data.firebase.LessonProgress
import com.example.data.firebase.PuzzleProgress
import com.example.ui.components.DailyChallengeBannerCard

@Composable
fun PuzzlesScreen(
    puzzleProgress: Map<String, PuzzleProgress>,
    lessonProgress: Map<String, LessonProgress>,
    gateProgress: Map<String, GateProgress>,
    dailyCompletions: Map<String, DailyCompletion>,
    onOpenPuzzle: (ChessPuzzle) -> Unit,
    onOpenDailyChallenge: (DailyScenario, String) -> Unit,
    onShowLockedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDifficulty by remember { mutableStateOf<PuzzleDifficulty?>(null) }
    val allPuzzles = ChessPuzzles.puzzles
    val solvedCount = allPuzzles.count { puzzleProgress[it.id]?.solved == true }
    val nextUnsolved = allPuzzles.firstOrNull { puzzleProgress[it.id]?.solved != true } ?: allPuzzles.first()

    val filtered = remember(selectedDifficulty) {
        if (selectedDifficulty == null) allPuzzles
        else allPuzzles.filter { it.difficulty == selectedDifficulty }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            DailyChallengeBannerCard(
                lessonProgress = lessonProgress,
                gateProgress = gateProgress,
                dailyCompletions = dailyCompletions,
                onStartDaily = onOpenDailyChallenge,
                onLockedClick = onShowLockedMessage
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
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
                                Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tactical Training Lab",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "$solvedCount of ${allPuzzles.size} puzzles solved",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Button(
                        onClick = { onOpenPuzzle(nextUnsolved) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("solve_next_puzzle_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Next")
                    }
                }
            }
        }

        // Difficulty filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text("All (${allPuzzles.size})") },
                    modifier = Modifier.testTag("puzzle_filter_all")
                )
                PuzzleDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = diff },
                        label = { Text(diff.label) },
                        modifier = Modifier.testTag("puzzle_filter_${diff.name.lowercase()}")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { puzzle ->
            val prog = puzzleProgress[puzzle.id]
            val solved = prog?.solved == true
            val stars = (prog?.stars ?: 0L).toInt().coerceIn(0, 3)

            Card(
                onClick = { onOpenPuzzle(puzzle) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (solved) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("puzzle_card_${puzzle.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = difficultyColor(puzzle.difficulty).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "#${puzzle.number}",
                                style = MaterialTheme.typography.titleMedium,
                                color = difficultyColor(puzzle.difficulty),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = puzzle.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (solved) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Solved",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = difficultyColor(puzzle.difficulty).copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = puzzle.difficulty.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = difficultyColor(puzzle.difficulty),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = puzzle.theme,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(3) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < stars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Text(
                            text = "+${puzzle.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun difficultyColor(diff: PuzzleDifficulty): Color = when (diff) {
    PuzzleDifficulty.BEGINNER -> MaterialTheme.colorScheme.secondary
    PuzzleDifficulty.EXPLORER -> MaterialTheme.colorScheme.primary
    PuzzleDifficulty.TACTICIAN -> MaterialTheme.colorScheme.tertiary
    PuzzleDifficulty.MASTER -> MaterialTheme.colorScheme.error
}
