package com.needora.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.model.DisasterQuiz
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.PreparednessActivity
import com.needora.app.model.QuizAttemptResult
import com.needora.app.ui.components.EmptyStateCard
import com.needora.app.ui.components.severityColor
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusSafe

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
    val targetId: String? = null
)

@Composable
fun ActivitiesScreen(
    uiState: NeedoraUiState,
    onQuizClick: (String) -> Unit = {},
    onActivityCompleted: (String) -> Unit = {},
    onAlertClick: (String) -> Unit,
    onShelterClick: (String) -> Unit,
    onRequestsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var feedFilter by remember { mutableStateOf(ActivityFilter.ALL) }
    val tabs = listOf("Quizzes", "Drills", "Feed")

    val allEntries = remember(uiState.alerts, uiState.requests, uiState.savedShelterIds, uiState.checkedPreparednessIds) {
        buildList {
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
                text = "Awareness quizzes, safety drills & live activity feed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) }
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
                        totalDrills = uiState.preparednessActivities.size
                    )
                }

                items(uiState.quizzes, key = { it.id }) { quiz ->
                    QuizSummaryCard(
                        quiz = quiz,
                        result = uiState.quizResults[quiz.id],
                        onClick = { onQuizClick(quiz.id) }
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
                        onCorrectAnswered = { onActivityCompleted(activity.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }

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
                                            ActivityFilter.REQUESTS -> onRequestsClick()
                                            ActivityFilter.ALL -> Unit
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
}

@Composable
private fun AwarenessXpBanner(
    xp: Int,
    quizzesDone: Int,
    totalQuizzes: Int,
    drillsDone: Int,
    totalDrills: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(colors = listOf(BlueDeep, BlueMid, BlueBright)))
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
                    text = "Quizzes $quizzesDone/$totalQuizzes · Drills $drillsDone/$totalDrills",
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
    onClick: () -> Unit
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
                        color = (if (result.passed) StatusSafe else BluePrimary).copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${result.correctCount}/${result.totalCount}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (result.passed) StatusSafe else BluePrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (result != null) "Best score: ${result.percentage}%" else "Instant answer validation",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
    onCorrectAnswered: () -> Unit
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
                    Text("+${activity.points} XP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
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
                    if (selectedOption != null) {
                        validated = true
                        if (selectedOption == activity.correctOptionIndex) {
                            onCorrectAnswered()
                        }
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
