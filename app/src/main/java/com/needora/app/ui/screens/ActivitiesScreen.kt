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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolunteerActivism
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.model.NeedoraUiState
import com.needora.app.ui.components.EmptyStateCard
import com.needora.app.ui.components.severityColor
import com.needora.app.ui.theme.BluePrimary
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
    onAlertClick: (String) -> Unit,
    onShelterClick: (String) -> Unit,
    onRequestsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(ActivityFilter.ALL) }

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
        selectedFilter == ActivityFilter.ALL || it.type == selectedFilter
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
                text = "Recent alerts, relief updates & saved shelters",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ActivityFilter.entries) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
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
