package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyScenario
import com.example.data.DailyScenarios
import com.example.data.ProgressionRules
import com.example.data.firebase.DailyCompletion
import com.example.data.firebase.GateProgress
import com.example.data.firebase.LessonProgress

@Composable
fun DailyChallengeBannerCard(
    lessonProgress: Map<String, LessonProgress>,
    gateProgress: Map<String, GateProgress>,
    dailyCompletions: Map<String, DailyCompletion>,
    onStartDaily: (scenario: DailyScenario, dateKey: String) -> Unit,
    onLockedClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val level1Done = ProgressionRules.levelOneCompletedCount(lessonProgress)
    val requiredForDaily = ProgressionRules.REQUIRED_LEVEL_1_CHAPTERS_FOR_DAILY
    val isUnlocked = ProgressionRules.isDailyChallengeUnlocked(lessonProgress)
    val unlockedLevel = ProgressionRules.currentUnlockedLevel(lessonProgress, gateProgress)
    val dateKey = DailyScenarios.todayDateKey()
    val scenario = DailyScenarios.forLevelAndDate(unlockedLevel, dateKey)
    val todayCompletion = dailyCompletions[dateKey]
    val solvedToday = todayCompletion?.solved == true
    val solvedStars = (todayCompletion?.stars ?: 0L).toInt().coerceIn(0, 3)

    if (!isUnlocked) {
        val remaining = (requiredForDaily - level1Done).coerceAtLeast(1)
        Card(
            onClick = {
                onLockedClick("Complete $remaining more Level 1 chapter${if (remaining == 1) "" else "s"} to unlock Daily Challenges!")
            },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(18.dp),
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .testTag("daily_challenge_locked_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Daily challenge locked",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Daily Scenario Challenge • Locked",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Finish 3 chapters in Level 1 to unlock ($level1Done / $requiredForDaily done)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { (level1Done.toFloat() / requiredForDaily).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }
    } else {
        val moveLabel = if (scenario.movesRequired == 1) "1 Move" else "${scenario.movesRequired} Moves"
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (solvedToday) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                }
            ),
            border = BorderStroke(
                1.5.dp,
                if (solvedToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .testTag("daily_challenge_card")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = if (solvedToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (solvedToday) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "DAILY CHALLENGE • LEVEL $unlockedLevel",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (solvedToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = moveLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = scenario.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (solvedToday) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Solved Today!",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Row {
                                repeat(3) { idx ->
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = if (idx < solvedStars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "${scenario.theme} • +${scenario.xpReward} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (solvedToday) {
                    OutlinedButton(
                        onClick = { onStartDaily(scenario, dateKey) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("open_daily_challenge_button")
                    ) {
                        Text("Replay")
                    }
                } else {
                    Button(
                        onClick = { onStartDaily(scenario, dateKey) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("open_daily_challenge_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Play")
                    }
                }
            }
        }
    }
}
