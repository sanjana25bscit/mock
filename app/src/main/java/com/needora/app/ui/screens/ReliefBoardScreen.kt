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
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.needora.app.data.ReliefFormErrors
import com.needora.app.data.ReliefRequestValidator
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.PriorityLevel
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.ui.components.EmptyStateCard
import com.needora.app.ui.components.NeedoraSearchField
import com.needora.app.ui.components.RequestStatusPill
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusSafe

private val HighOrange = Color(0xFFEA580C)

private fun priorityColor(level: PriorityLevel): Color = when (level) {
    PriorityLevel.CRITICAL -> StatusCritical
    PriorityLevel.HIGH -> HighOrange
    PriorityLevel.MEDIUM -> BluePrimary
    PriorityLevel.LOW -> StatusSafe
}

private fun priorityIcon(level: PriorityLevel): ImageVector = when (level) {
    PriorityLevel.CRITICAL -> Icons.Rounded.PriorityHigh
    PriorityLevel.HIGH -> Icons.Rounded.ArrowUpward
    PriorityLevel.MEDIUM -> Icons.Rounded.DragHandle
    PriorityLevel.LOW -> Icons.Rounded.ArrowDownward
}

private fun urgencyColor(urgency: RequestUrgency): Color = when (urgency) {
    RequestUrgency.CRITICAL -> StatusCritical
    RequestUrgency.HIGH -> HighOrange
    RequestUrgency.MEDIUM -> BluePrimary
    RequestUrgency.LOW -> StatusSafe
}

@Composable
fun ReliefBoardScreen(
    uiState: NeedoraUiState,
    openRequestDialogInitially: Boolean = false,
    onOpenRequestForm: (() -> Unit)? = null,
    onSubmitRequest: (ReliefCategory, String, String, String, Int) -> Unit,
    onMarkResolved: (String) -> Unit,
    onUpdateStatus: (String, RequestStatus) -> Unit = { id, status ->
        if (status == RequestStatus.RESOLVED) onMarkResolved(id)
    },
    onUpdatePriority: (String, RequestUrgency, RequestImportance) -> Unit = { _, _, _ -> },
    onRequestClick: (String) -> Unit = {},
    onDismissBanner: () -> Unit,
    onOpenSheltersClick: () -> Unit,
    onOpenHotlinesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<RequestStatus?>(null) }
    var selectedLevel by remember { mutableStateOf<PriorityLevel?>(null) }
    var selectedCategory by remember { mutableStateOf<ReliefCategory?>(null) }
    var groupByLevel by remember { mutableStateOf(true) }
    var showNewDialog by remember(openRequestDialogInitially) { mutableStateOf(openRequestDialogInitially) }
    var editingPriorityRequest by remember { mutableStateOf<ReliefRequest?>(null) }

    val normalizedQuery = searchQuery.trim().lowercase()
    val hasActiveFilter = searchQuery.isNotBlank() ||
        selectedStatus != null ||
        selectedLevel != null ||
        selectedCategory != null

    val baseFiltered = uiState.requests
        .filter { selectedStatus == null || it.status == selectedStatus }
        .filter { selectedLevel == null || it.priorityLevel == selectedLevel }
        .filter { selectedCategory == null || it.category == selectedCategory }
        .filter { req ->
            normalizedQuery.isEmpty() ||
                req.title.lowercase().contains(normalizedQuery) ||
                req.id.lowercase().contains(normalizedQuery) ||
                req.location.lowercase().contains(normalizedQuery) ||
                req.notes.lowercase().contains(normalizedQuery) ||
                req.requesterName.lowercase().contains(normalizedQuery) ||
                req.category.label.lowercase().contains(normalizedQuery) ||
                req.priorityLevel.label.lowercase().contains(normalizedQuery)
        }
        .sortedWith(
            compareByDescending<ReliefRequest> { it.priorityScore }
                .thenByDescending { it.urgency.weight }
                .thenByDescending { it.importance.weight }
        )

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Prioritization Board",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Critical, High, Medium & Low classification",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            if (onOpenRequestForm != null) onOpenRequestForm()
                            else showNewDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Request")
                    }
                }
            }

            // Search Bar
            item {
                NeedoraSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search title, REQ ID, location, requester..."
                )
            }

            // Blue & White 4-Level Priority Classification Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(colors = listOf(BlueDeep, BlueMid, BlueBright)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Priority Classification",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Tap any level to filter the queue",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDBEAFE)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { groupByLevel = !groupByLevel },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (groupByLevel) Icons.Rounded.ViewAgenda else Icons.AutoMirrored.Rounded.ViewList,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (groupByLevel) "Grouped" else "Ranked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PriorityLevel.entries.forEach { level ->
                                val count = uiState.requests.count {
                                    it.priorityLevel == level && it.status != RequestStatus.RESOLVED
                                }
                                PrioritySummaryTile(
                                    level = level,
                                    count = count,
                                    selected = selectedLevel == level,
                                    onClick = {
                                        selectedLevel = if (selectedLevel == level) null else level
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick shortcuts to Shelters & Hotlines
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSheltersClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.NightShelter, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shelters (${uiState.openSheltersCount})")
                    }
                    OutlinedButton(
                        onClick = onOpenHotlinesClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hotlines")
                    }
                }
            }

            if (uiState.lastRequestId != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Added to priority queue · ${uiState.lastRequestId}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(onClick = onDismissBanner) {
                                Text("OK")
                            }
                        }
                    }
                }
            }

            // Priority Level Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("All Priorities") }
                        )
                    }
                    items(PriorityLevel.entries) { level ->
                        FilterChip(
                            selected = selectedLevel == level,
                            onClick = {
                                selectedLevel = if (selectedLevel == level) null else level
                            },
                            label = { Text(level.label) }
                        )
                    }
                }
            }

            // Relief Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All Types") }
                        )
                    }
                    items(ReliefCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            // Status Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null },
                            label = { Text("All Status (${uiState.requests.size})") }
                        )
                    }
                    items(RequestStatus.entries) { status ->
                        val count = uiState.requests.count { it.status == status }
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = {
                                selectedStatus = if (selectedStatus == status) null else status
                            },
                            label = { Text("${status.label} ($count)") }
                        )
                    }
                }
            }

            // Matching Count & Clear Filters Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${baseFiltered.size} ${if (baseFiltered.size == 1) "request" else "requests"} matching",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (hasActiveFilter) {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedStatus = null
                                selectedLevel = null
                                selectedCategory = null
                            }
                        ) {
                            Text("Clear filters")
                        }
                    }
                }
            }

            if (baseFiltered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No matching requests",
                        subtitle = "Clear filters or tap Request to add a new relief item."
                    )
                }
            } else if (groupByLevel) {
                PriorityLevel.entries.forEach { level ->
                    val levelRequests = baseFiltered.filter { it.priorityLevel == level }
                    if (levelRequests.isNotEmpty()) {
                        item(key = "header_${level.name}") {
                            PriorityLaneHeader(level = level, count = levelRequests.size)
                        }
                        items(levelRequests, key = { it.id }) { request ->
                            PrioritizedRequestCard(
                                request = request,
                                onClick = { onRequestClick(request.id) },
                                onAdjustPriority = { editingPriorityRequest = request },
                                onDispatch = { onUpdateStatus(request.id, RequestStatus.DISPATCHED) },
                                onResolve = { onUpdateStatus(request.id, RequestStatus.RESOLVED) }
                            )
                        }
                    }
                }
            } else {
                items(baseFiltered, key = { it.id }) { request ->
                    PrioritizedRequestCard(
                        request = request,
                        onClick = { onRequestClick(request.id) },
                        onAdjustPriority = { editingPriorityRequest = request },
                        onDispatch = { onUpdateStatus(request.id, RequestStatus.DISPATCHED) },
                        onResolve = { onUpdateStatus(request.id, RequestStatus.RESOLVED) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }

    editingPriorityRequest?.let { req ->
        PriorityAdjustDialog(
            request = req,
            onDismiss = { editingPriorityRequest = null },
            onSave = { urgency, importance ->
                onUpdatePriority(req.id, urgency, importance)
                editingPriorityRequest = null
            }
        )
    }

    if (showNewDialog) {
        BoardRequestDialog(
            defaultLocation = uiState.profile.primaryAddress,
            onDismiss = { showNewDialog = false },
            onSubmit = { category, title, location, notes ->
                onSubmitRequest(category, title, location, notes, 1)
                showNewDialog = false
            }
        )
    }
}

@Composable
private fun PrioritySummaryTile(
    level: PriorityLevel,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = priorityColor(level)
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) accent else Color.White.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) accent.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = priorityIcon(level),
                    contentDescription = level.label,
                    tint = if (selected) accent else Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else Color.White
            )
            Text(
                text = level.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color(0xFFEFF6FF),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PriorityLaneHeader(level: PriorityLevel, count: Int) {
    val accent = priorityColor(level)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = priorityIcon(level),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = "${level.label} Priority",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = level.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = accent.copy(alpha = 0.14f)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun PriorityMeter(level: PriorityLevel) {
    val activeColor = priorityColor(level)
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .width(12.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (index < level.segmentCount) activeColor
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
            )
        }
    }
}

@Composable
private fun PrioritizedRequestCard(
    request: ReliefRequest,
    onClick: () -> Unit,
    onAdjustPriority: () -> Unit,
    onDispatch: () -> Unit,
    onResolve: () -> Unit
) {
    val pColor = priorityColor(request.priorityLevel)
    val uColor = urgencyColor(request.urgency)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(190.dp)
                    .background(pColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Row: Icon Priority Badge + 4-Bar Visual Meter + Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = pColor.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = priorityIcon(request.priorityLevel),
                                    contentDescription = null,
                                    tint = pColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = request.priorityLevel.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = pColor
                                )
                            }
                        }
                        PriorityMeter(level = request.priorityLevel)
                    }
                    RequestStatusPill(status = request.status)
                }

                // Title & Description
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = request.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Urgency, Importance & Score Pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = uColor.copy(alpha = 0.11f)
                        ) {
                            Text(
                                text = "Urgency: ${request.urgency.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = uColor,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = "Impact: ${request.importance.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Score ${request.priorityScore}/10",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Location, People, Time
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(request.location, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.People, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${request.peopleCount}", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(request.submittedAgo, style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Actions Row
                if (request.status != RequestStatus.RESOLVED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onAdjustPriority) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Prioritize")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (request.status == RequestStatus.ACTIVE) {
                                OutlinedButton(
                                    onClick = onDispatch,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Dispatch")
                                }
                            }
                            Button(
                                onClick = onResolve,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Resolve")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityAdjustDialog(
    request: ReliefRequest,
    onDismiss: () -> Unit,
    onSave: (RequestUrgency, RequestImportance) -> Unit
) {
    var urgency by remember(request.id) { mutableStateOf(request.urgency) }
    var importance by remember(request.id) { mutableStateOf(request.importance) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adjust Priority") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Urgency (how soon)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RequestUrgency.entries) { level ->
                            FilterChip(
                                selected = urgency == level,
                                onClick = { urgency = level },
                                label = { Text(level.label) }
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Importance (impact)", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RequestImportance.entries) { level ->
                            FilterChip(
                                selected = importance == level,
                                onClick = { importance = level },
                                label = { Text(level.label) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(urgency, importance) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun BoardRequestDialog(
    defaultLocation: String,
    onDismiss: () -> Unit,
    onSubmit: (ReliefCategory, String, String, String) -> Unit
) {
    var category by remember { mutableStateOf(ReliefCategory.RESCUE) }
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf(defaultLocation) }
    var notes by remember { mutableStateOf("") }
    var errors by remember { mutableStateOf(ReliefFormErrors()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Relief Request") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!errors.isValid && errors.summaryMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StatusCritical.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, StatusCritical.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = errors.summaryMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusCritical,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ReliefCategory.entries) { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = { category = option },
                            label = { Text(option.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (errors.titleError != null) errors = errors.copy(titleError = null)
                    },
                    label = { Text("Request summary *") },
                    placeholder = { Text("e.g., Drinking water needed") },
                    isError = errors.titleError != null,
                    supportingText = errors.titleError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        if (errors.locationError != null) errors = errors.copy(locationError = null)
                    },
                    label = { Text("Location / landmark *") },
                    isError = errors.locationError != null,
                    supportingText = errors.locationError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Details (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val result = ReliefRequestValidator.validateQuickRequest(title, location)
                    errors = result
                    if (result.isValid) {
                        onSubmit(category, title.trim(), location.trim(), notes.trim())
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
