package com.needora.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.model.DisasterQuiz
import com.needora.app.model.DrillAttemptResult
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.PreparednessActivity
import com.needora.app.model.QuizAttemptResult
import com.needora.app.ui.components.EmptyStateCard
import com.needora.app.ui.components.SectionHeader
import com.needora.app.ui.components.severityColor
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusSafe
import com.needora.app.ui.theme.StatusWarning

private enum class ActivityFilter(val label: String) {
    ALL("All"),
    ALERTS("Alerts"),
    REQUESTS("Requests"),
    SHELTERS("Shelters")
}

private data class ActivityEntry(
    val id: String,
    val type: ActivityFilter,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector,
    val targetId: String? = null,
    val logType: String? = null
)

@Composable
fun ActivitiesScreen(
    uiState: NeedoraUiState,
    onAlertClick: (String) -> Unit,
    onShelterClick: (String) -> Unit,
    onRequestsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRequestClick: (String) -> Unit = { onRequestsClick() },
    onQuizClick: (String) -> Unit = {},
    onDrillAttempt: (String, Int) -> Unit = { _, _ -> },
    onActivityCompleted: (String) -> Unit = {},
    onOpenChecklistClick: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var feedFilter by remember { mutableStateOf(ActivityFilter.ALL) }
    var reviewQuiz by remember { mutableStateOf<DisasterQuiz?>(null) }
    val tabs = listOf("Quizzes", "Drills", "Summary", "Feed")

    val allEntries = remember(
        uiState.userActivityLogs,
        uiState.alerts,
        uiState.requests,
        uiState.savedShelterIds,
        uiState.checkedPreparednessIds
    ) {
        buildList {
            uiState.userActivityLogs.forEach { log ->
                add(
                    ActivityEntry(
                        id = log.id,
                        type = ActivityFilter.ALL,
                        title = log.title,
                        subtitle = log.subtitle,
                        timeLabel = log.timestamp,
                        badge = log.badge,
                        accent = when (log.type) {
                            "QUIZ" -> BluePrimary
                            "DRILL" -> StatusSafe
                            "LEARN" -> Color(0xFF0284C7)
                            else -> StatusSafe
                        },
                        icon = when (log.type) {
                            "QUIZ" -> Icons.Rounded.Quiz
                            "DRILL" -> Icons.Rounded.EmojiEvents
                            else -> Icons.Rounded.CheckCircle
                        },
                        logType = log.type
                    )
                )
            }
            uiState.requests.forEach { req ->
                add(
                    ActivityEntry(
                        id = "act_req_${req.id}",
                        type = ActivityFilter.REQUESTS,
                        title = req.title,
                        subtitle = "${req.category.label} · ${req.location}",
                        timeLabel = req.submittedAgo,
                        badge = req.status.label,
                        accent = if (req.status.name == "RESOLVED") StatusSafe else BluePrimary,
                        icon = Icons.Rounded.VolunteerActivism,
                        targetId = req.id
                    )
                )
            }
            uiState.alerts.forEach { alert ->
                add(
                    ActivityEntry(
                        id = "act_al_${alert.id}",
                        type = ActivityFilter.ALERTS,
                        title = alert.title,
                        subtitle = alert.area,
                        timeLabel = alert.issuedAgo,
                        badge = alert.severity.label,
                        accent = severityColor(alert.severity),
                        icon = Icons.Rounded.Campaign,
                        targetId = alert.id
                    )
                )
            }
            uiState.shelters.filter { it.id in uiState.savedShelterIds }.forEach { shelter ->
                add(
                    ActivityEntry(
                        id = "act_sh_${shelter.id}",
                        type = ActivityFilter.SHELTERS,
                        title = "Saved: ${shelter.name}",
                        subtitle = "${shelter.availableBeds} beds open · ${shelter.distanceKm} km away",
                        timeLabel = shelter.openHours,
                        badge = shelter.status.label,
                        accent = Color(0xFF0284C7),
                        icon = Icons.Rounded.Bookmark,
                        targetId = shelter.id
                    )
                )
            }
            add(
                ActivityEntry(
                    id = "act_kit_progress",
                    type = ActivityFilter.ALL,
                    title = "Emergency kit updated",
                    subtitle = "${uiState.checkedPreparednessIds.size} of ${uiState.preparednessItems.size} essentials checked",
                    timeLabel = "Synced",
                    badge = "${(uiState.preparednessProgress * 100).toInt()}%",
                    accent = StatusSafe,
                    icon = Icons.Rounded.CheckCircle
                )
            )
        }
    }

    val visibleEntries = allEntries.filter {
        feedFilter == ActivityFilter.ALL || it.type == feedFilter
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Activities",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Scores, correct answers, drills & performance summary",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, maxLines = 1) }
                )
            }
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AwarenessXpBanner(
                        xp = uiState.awarenessScoreXp,
                        quizzesDone = uiState.completedQuizzesCount,
                        totalQuizzes = uiState.quizzes.size,
                        drillsDone = uiState.completedActivityIds.size,
                        totalDrills = uiState.preparednessActivities.size,
                        onViewSummaryClick = { selectedTab = 2 }
                    )
                }

                items(uiState.quizzes, key = { it.id }) { quiz ->
                    QuizSummaryCard(
                        quiz = quiz,
                        result = uiState.quizResults[quiz.id],
                        onClick = { onQuizClick(quiz.id) },
                        onReviewClick = { reviewQuiz = quiz }
                    )
                }
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }

            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Pick the safest answer and validate right away",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(uiState.preparednessActivities, key = { it.id }) { activity ->
                    InteractiveDrillCard(
                        activity = activity,
                        isCompleted = activity.id in uiState.completedActivityIds,
                        drillResult = uiState.drillResults[activity.id],
                        onSubmitAttempt = { selectedIdx ->
                            onDrillAttempt(activity.id, selectedIdx)
                            if (selectedIdx == activity.correctOptionIndex) {
                                onActivityCompleted(activity.id)
                            }
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }

            2 -> PerformanceSummaryTab(
                uiState = uiState,
                onStartQuiz = onQuizClick,
                onReviewQuiz = { reviewQuiz = it },
                onOpenDrills = { selectedTab = 1 },
                onOpenChecklist = onOpenChecklistClick
            )

            else -> Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ActivityFilter.entries) { filter ->
                        FilterChip(
                            selected = feedFilter == filter,
                            onClick = { feedFilter = filter },
                            label = { Text(filter.label) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    if (visibleEntries.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No recent activity",
                                subtitle = "Updates for alerts, requests, and saved shelters will appear here."
                            )
                        }
                    } else {
                        items(visibleEntries, key = { it.id }) { entry ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        when (entry.type) {
                                            ActivityFilter.ALERTS -> entry.targetId?.let(onAlertClick)
                                            ActivityFilter.SHELTERS -> entry.targetId?.let(onShelterClick)
                                            ActivityFilter.REQUESTS -> {
                                                val reqId = entry.targetId
                                                if (reqId != null) onRequestClick(reqId)
                                                else onRequestsClick()
                                            }
                                            ActivityFilter.ALL -> when (entry.logType) {
                                                "QUIZ" -> selectedTab = 0
                                                "DRILL" -> selectedTab = 1
                                                "CHECKLIST" -> onOpenChecklistClick()
                                                else -> selectedTab = 2
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(entry.accent.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = entry.icon,
                                            contentDescription = null,
                                            tint = entry.accent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = entry.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = entry.timeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = entry.accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = entry.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = entry.accent,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }
        }
    }

    reviewQuiz?.let { quiz ->
        QuizAnswerKeyDialog(
            quiz = quiz,
            result = uiState.quizResults[quiz.id],
            onDismiss = { reviewQuiz = null }
        )
    }
}

@Composable
private fun PerformanceSummaryTab(
    uiState: NeedoraUiState,
    onStartQuiz: (String) -> Unit,
    onReviewQuiz: (DisasterQuiz) -> Unit,
    onOpenDrills: () -> Unit,
    onOpenChecklist: () -> Unit
) {
    val animatedCompletion by animateFloatAsState(
        targetValue = uiState.overallCompletionPercent / 100f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "overall_performance_ring"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overall Performance Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(colors = listOf(BlueDeep, BlueMid, BlueBright)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 9.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.22f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = Color.White,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedCompletion,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${uiState.overallCompletionPercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "overall",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = uiState.performanceSummaryLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${uiState.awarenessScoreXp} / ${uiState.maxAwarenessScoreXp} XP",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Quiz accuracy: ${uiState.overallQuizAccuracyPercent}% · ${uiState.passedQuizzesCount}/${uiState.quizzes.size} passed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFDBEAFE)
                        )
                    }
                }
            }
        }

        // 3 Performance KPI Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryKpiTile(
                    value = "${uiState.completedQuizzesCount}/${uiState.quizzes.size}",
                    label = "Quizzes Done",
                    accent = BluePrimary,
                    modifier = Modifier.weight(1f)
                )
                SummaryKpiTile(
                    value = "${uiState.totalQuizCorrectCount}/${uiState.totalQuizQuestionsAvailable}",
                    label = "Correct Answers",
                    accent = StatusSafe,
                    modifier = Modifier.weight(1f)
                )
                SummaryKpiTile(
                    value = "${uiState.completedActivityIds.size}/${uiState.preparednessActivities.size}",
                    label = "Drills Passed",
                    accent = Color(0xFF0284C7),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quiz-by-Quiz Scores & Answer Keys
        item { SectionHeader(title = "Quiz scores & status") }
        items(uiState.quizzes, key = { "sum_${it.id}" }) { quiz ->
            val result = uiState.quizResults[quiz.id]
            val statusColor = when {
                result == null -> MaterialTheme.colorScheme.onSurfaceVariant
                result.passed -> StatusSafe
                else -> StatusWarning
            }
            val statusText = result?.statusLabel ?: "Not Started"
            val progressFrac = if (result == null) 0f else result.percentage / 100f

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(quiz.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (result != null) {
                                    "Score: ${result.correctCount}/${result.totalCount} (${result.percentage}%) · ${result.attemptCount} ${if (result.attemptCount == 1) "attempt" else "attempts"}"
                                } else {
                                    "${quiz.questions.size} questions · Not attempted yet"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = statusColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { onReviewQuiz(quiz) }) {
                            Text("Correct Answers")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        OutlinedButton(
                            onClick = { onStartQuiz(quiz.id) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(if (result == null) "Start" else "Retake")
                        }
                    }
                }
            }
        }

        // Preparedness Drills Breakdown
        item {
            SectionHeader(
                title = "Preparedness drills",
                actionLabel = "Open Drills",
                onActionClick = onOpenDrills
            )
        }
        items(uiState.preparednessActivities, key = { "sum_drill_${it.id}" }) { activity ->
            val drillResult = uiState.drillResults[activity.id]
            val completed = activity.id in uiState.completedActivityIds
            val statusColor = when {
                completed -> StatusSafe
                drillResult != null && !drillResult.isCorrect -> StatusWarning
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val statusLabel = when {
                completed -> "Completed"
                drillResult != null -> "Retry Needed"
                else -> "Pending"
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(activity.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = statusColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = if (drillResult != null) {
                            "Score: ${if (completed) activity.points else 0}/${activity.points} XP · ${drillResult.attempts} ${if (drillResult.attempts == 1) "try" else "tries"}"
                        } else {
                            "Worth ${activity.points} XP · Not attempted"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (completed) {
                        Text(
                            text = "Correct answer: ${activity.options[activity.correctOptionIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusSafe,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Learning Progress Card (Guides & Playbooks)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Learning progress (saved locally)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${uiState.readGuideIds.size}/${uiState.preparednessResources.size} guides read · ${uiState.reviewedCategoryIds.size}/${uiState.disasterCategories.size} playbooks reviewed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${uiState.learningProgressPercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = BluePrimary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { uiState.learningProgressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = BluePrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Emergency Kit Checklist Summary Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenChecklist),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Checklist, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Emergency Go-Bag Checklist", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${uiState.completedChecklistCount}/${uiState.totalChecklistCount} packed (${(uiState.preparednessProgress * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (uiState.isChecklistComplete) "Complete" else "Open",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (uiState.isChecklistComplete) StatusSafe else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SummaryKpiTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuizAnswerKeyDialog(
    quiz: DisasterQuiz,
    result: QuizAttemptResult?,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${quiz.title} — Answers") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (result != null) {
                    Text(
                        text = "Your best score: ${result.correctCount}/${result.totalCount} (${result.percentage}% · ${result.statusLabel})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (result.passed) StatusSafe else StatusWarning
                    )
                }
                quiz.questions.forEachIndexed { idx, q ->
                    val picked = result?.selectedAnswers?.get(q.id)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Q${idx + 1}. ${q.prompt}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (picked != null && picked != q.correctIndex) {
                                Text(
                                    text = "Your answer: ${q.options[picked]}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = StatusCritical
                                )
                            }
                            Text(
                                text = "Correct: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StatusSafe,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun AwarenessXpBanner(
    xp: Int,
    quizzesDone: Int,
    totalQuizzes: Int,
    drillsDone: Int,
    totalDrills: Int,
    onViewSummaryClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = listOf(BlueDeep, BlueMid, BlueBright)))
            .clickable(onClick = onViewSummaryClick)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Safety Awareness Score",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                }
                Text(
                    text = "$xp XP Earned",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Quizzes $quizzesDone/$totalQuizzes · Drills $drillsDone/$totalDrills · Tap for Summary",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFDBEAFE)
                )
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun QuizSummaryCard(
    quiz: DisasterQuiz,
    result: QuizAttemptResult?,
    onClick: () -> Unit,
    onReviewClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (result?.passed == true) StatusSafe.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(quiz.accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(quiz.icon, contentDescription = null, tint = quiz.accentColor, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(quiz.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "${quiz.questions.size} questions · ${quiz.difficulty} · ${quiz.durationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (result != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = (if (result.passed) StatusSafe else StatusWarning).copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${result.correctCount}/${result.totalCount} · ${result.statusLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (result.passed) StatusSafe else StatusWarning,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (result != null) {
                    TextButton(onClick = onReviewClick) {
                        Text("View Answers")
                    }
                } else {
                    Text(
                        text = "Instant answer validation",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (result != null) "Retake" else "Start")
                }
            }
        }
    }
}

@Composable
private fun InteractiveDrillCard(
    activity: PreparednessActivity,
    isCompleted: Boolean,
    drillResult: DrillAttemptResult?,
    onSubmitAttempt: (Int) -> Unit
) {
    var selectedOption by remember(activity.id) { mutableStateOf<Int?>(null) }
    var validated by remember(activity.id) { mutableStateOf(false) }
    val isCorrect = selectedOption == activity.correctOptionIndex

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) StatusSafe.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = activity.accentColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = activity.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = activity.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSafe, modifier = Modifier.size(16.dp))
                        Text("Completed · +${activity.points} XP", style = MaterialTheme.typography.labelSmall, color = StatusSafe, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = if (drillResult != null) "Try ${drillResult.attempts} · ${activity.points} XP"
                        else "+${activity.points} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(activity.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(activity.scenarioPrompt, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                activity.options.forEachIndexed { index, option ->
                    val chosen = selectedOption == index
                    val right = index == activity.correctOptionIndex
                    val border = when {
                        validated && right -> StatusSafe
                        validated && chosen && !right -> StatusCritical
                        chosen -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outline
                    }
                    val bg = when {
                        validated && right -> StatusSafe.copy(alpha = 0.10f)
                        validated && chosen && !right -> StatusCritical.copy(alpha = 0.10f)
                        chosen -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedOption = index
                                validated = false
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(1.dp, border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (validated && right) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusSafe, modifier = Modifier.size(18.dp))
                            } else if (validated && chosen && !right) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = StatusCritical, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            if (validated) {
                val color = if (isCorrect) StatusSafe else StatusCritical
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.30f))
                ) {
                    Text(
                        text = if (isCorrect) activity.feedbackCorrect else activity.feedbackIncorrect,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val chosen = selectedOption
                    if (chosen != null) {
                        validated = true
                        onSubmitAttempt(chosen)
                    }
                },
                enabled = selectedOption != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (validated && !isCorrect) "Try Again" else "Validate Answer")
            }
        }
    }
}
