package com.example.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.data.ChessCurriculum
import com.example.data.ChessLesson
import com.example.data.DailyScenario
import com.example.data.LevelGateMatch
import com.example.data.LevelGateMatches
import com.example.data.ProgressionRules
import com.example.data.SkillTier
import com.example.data.local.DailyCompletion
import com.example.data.local.GateProgress
import com.example.data.local.LessonProgress
import com.example.data.local.UserProfile
import com.example.ui.components.AsyncDrawableImage
import com.example.ui.components.ChessPieceGraphic
import com.example.ui.components.DailyChallengeBannerCard

@Composable
fun LearnScreen(
    profile: UserProfile?,
    lessonProgress: Map<String, LessonProgress>,
    dailyCompletions: Map<String, DailyCompletion>,
    gateProgress: Map<String, GateProgress>,
    onOpenPieceGuide: () -> Unit,
    onOpenLesson: (ChessLesson) -> Unit,
    onOpenDailyChallenge: (DailyScenario, String) -> Unit,
    onOpenGateMatch: (LevelGateMatch) -> Unit,
    onShowLockedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lessons = ChessCurriculum.lessons
    val completedCount = lessons.count { lessonProgress[it.id]?.completed == true }
    val unlockedLevel = ProgressionRules.currentUnlockedLevel(lessonProgress, gateProgress)
    val unlockedTier = ProgressionRules.tierForLevelNumber(unlockedLevel)
    val pendingGate = LevelGateMatches.gateForLevel(unlockedLevel)?.takeIf { gate ->
        ProgressionRules.areTierLessonsCompleted(unlockedTier, lessonProgress) &&
            gateProgress[gate.gateId]?.passed != true
    }

    val nextLesson = lessons.firstOrNull { lesson ->
        val lvl = ProgressionRules.levelNumberForTier(lesson.tier)
        ProgressionRules.isLevelUnlocked(lvl, lessonProgress, gateProgress) &&
            lessonProgress[lesson.id]?.completed != true
    } ?: lessons.first()

    val groupedByTier = SkillTier.entries.mapNotNull { tier ->
        val items = lessons.filter { it.tier == tier }
        if (items.isEmpty()) null else tier to items
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Kingdom header banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
                    AsyncDrawableImage(
                        resId = R.drawable.img_hero_kingdom,
                        contentDescription = "ChessQuest learning kingdom",
                        contentScale = ContentScale.Crop,
                        placeholderColor = Color(0xFF142A4C),
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xDD142A4C), Color(0x66142A4C))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Level $unlockedLevel • ${unlockedTier.badgeTitle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD166),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${profile?.xp ?: 0} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Hi, ${profile?.displayName?.split(" ")?.firstOrNull() ?: "Explorer"}!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "$completedCount of ${lessons.size} lessons mastered",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE3ECFA)
                        )
                        LinearProgressIndicator(
                            progress = { (completedCount.toFloat() / lessons.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            color = Color(0xFFFFC145),
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        // Daily Scenario Challenge (Locked until 3 Level 1 chapters complete; 1-5 moves by level)
        item {
            DailyChallengeBannerCard(
                lessonProgress = lessonProgress,
                gateProgress = gateProgress,
                dailyCompletions = dailyCompletions,
                onStartDaily = onOpenDailyChallenge,
                onLockedClick = onShowLockedMessage
            )
        }

        // Meet the 6 Pieces Encyclopedia Card
        item {
            Card(
                onClick = onOpenPieceGuide,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("open_piece_guide_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Meet All 6 Chess Characters",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Interactive playground: tap any piece to test its moves, limits & captures!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Next Recommended Quest Card (highlights Gate Match when ready to graduate!)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(
                    1.5.dp,
                    if (pendingGate != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AsyncDrawableImage(
                        resId = R.drawable.img_coach_knight,
                        contentDescription = "Coach Knight",
                        contentScale = ContentScale.Crop,
                        placeholderColor = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                    )
                    if (pendingGate != null) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NEXT UP • GRADUATION MATCH",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = pendingGate.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Beat ${pendingGate.resolveBot().name} to unlock Level ${pendingGate.targetNextLevel}!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onOpenGateMatch(pendingGate) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("start_next_gate_button")
                        ) {
                            Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Battle")
                        }
                    } else {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NEXT UP • CHAPTER ${nextLesson.chapterNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nextLesson.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = nextLesson.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onOpenLesson(nextLesson) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("start_next_lesson_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Start")
                        }
                    }
                }
            }
        }

        // Grouped Lesson Chapters + Level Graduation Gate Matches
        groupedByTier.forEach { (tier, tierLessons) ->
            val levelNum = ProgressionRules.levelNumberForTier(tier)
            val tierUnlocked = ProgressionRules.isLevelUnlocked(levelNum, lessonProgress, gateProgress)
            val tierCompletedCount = tierLessons.count { lessonProgress[it.id]?.completed == true }
            val tierLessonsDone = tierCompletedCount == tierLessons.size
            val gate = LevelGateMatches.gateForLevel(levelNum)

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tier.label}: ${tier.badgeTitle}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = tier.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!tierUnlocked) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Lock,
                                    contentDescription = "Locked level",
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Locked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(tierLessons, key = { it.id }) { lesson ->
                val progress = lessonProgress[lesson.id]
                LessonCard(
                    lesson = lesson,
                    progress = progress,
                    isRecommended = tierUnlocked && lesson.id == nextLesson.id && pendingGate == null,
                    isLocked = !tierUnlocked,
                    onClick = {
                        if (tierUnlocked) {
                            onOpenLesson(lesson)
                        } else {
                            onShowLockedMessage(
                                "Finish Level ${levelNum - 1} chapters and win the Graduation AI Match to unlock ${tier.label}!"
                            )
                        }
                    },
                    modifier = Modifier.widthIn(max = 640.dp)
                )
            }

            if (gate != null) {
                item(key = gate.gateId) {
                    val isPassed = gateProgress[gate.gateId]?.passed == true
                    val canChallenge = tierUnlocked && tierLessonsDone
                    val remainingChapters = (tierLessons.size - tierCompletedCount).coerceAtLeast(0)
                    GateMatchCard(
                        gate = gate,
                        canChallenge = canChallenge,
                        isPassed = isPassed,
                        remainingChapters = remainingChapters,
                        onStartGateMatch = {
                            if (canChallenge) {
                                onOpenGateMatch(gate)
                            } else {
                                onShowLockedMessage(
                                    "Complete all ${tier.label} chapters first to unlock the Graduation AI Match!"
                                )
                            }
                        },
                        modifier = Modifier.widthIn(max = 640.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GateMatchCard(
    gate: LevelGateMatch,
    canChallenge: Boolean,
    isPassed: Boolean,
    remainingChapters: Int,
    onStartGateMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bot = gate.resolveBot()
    Card(
        onClick = onStartGateMatch,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isPassed -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                canChallenge -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        border = BorderStroke(
            width = if (canChallenge && !isPassed) 1.5.dp else 1.dp,
            color = when {
                isPassed -> MaterialTheme.colorScheme.secondary
                canChallenge -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            }
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gate_card_${gate.gateId}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = when {
                    isPassed -> MaterialTheme.colorScheme.secondary
                    canChallenge -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when {
                            isPassed -> Icons.Rounded.CheckCircle
                            canChallenge -> Icons.Rounded.WorkspacePremium
                            else -> Icons.Rounded.Lock
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = gate.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = when {
                        isPassed -> "Passed! Level ${gate.targetNextLevel} is unlocked (+${gate.xpReward} XP)"
                        canChallenge -> "Ready! Beat ${bot.name} (${bot.rating}) to unlock Level ${gate.targetNextLevel}"
                        else -> "Complete $remainingChapters more Level ${gate.level} chapter${if (remainingChapters == 1) "" else "s"} to challenge ${bot.name}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isPassed) {
                OutlinedButton(
                    onClick = onStartGateMatch,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("start_gate_${gate.gateId}")
                ) {
                    Text("Rematch")
                }
            } else if (canChallenge) {
                Button(
                    onClick = onStartGateMatch,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("start_gate_${gate.gateId}")
                ) {
                    Text("Battle AI")
                }
            }
        }
    }
}

@Composable
private fun LessonCard(
    lesson: ChessLesson,
    progress: LessonProgress?,
    isRecommended: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDone = progress?.completed == true
    val stars = (progress?.stars ?: 0L).toInt().coerceIn(0, 3)

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = when {
                isLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                isDone -> MaterialTheme.colorScheme.surface
                isRecommended -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (isRecommended) 1.5.dp else 1.dp,
            color = when {
                isLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                isRecommended -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            }
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isLocked) 0.78f else 1f)
            .testTag("lesson_card_${lesson.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked chapter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        ChessPieceGraphic(
                            piece = ChessPiece(lesson.featuredPiece, PieceColor.WHITE),
                            size = 38.dp
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Chapter ${lesson.chapterNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (idx < stars) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "+${lesson.xpReward} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
