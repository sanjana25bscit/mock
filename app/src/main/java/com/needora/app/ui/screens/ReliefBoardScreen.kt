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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.People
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.PriorityTier
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestImportance
import com.needora.app.model.RequestStatus
import com.needora.app.model.RequestUrgency
import com.needora.app.ui.components.EmptyStateCard
import com.needora.app.ui.components.RequestStatusPill
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusWarning

private fun tierColor(tier: PriorityTier): Color = when (tier) {
    PriorityTier.P1 -> StatusCritical
    PriorityTier.P2 -> StatusWarning
    PriorityTier.P3 -> BluePrimary
}

private fun urgencyColor(urgency: RequestUrgency): Color = when (urgency) {
    RequestUrgency.CRITICAL -> StatusCritical
    RequestUrgency.HIGH -> StatusWarning
    RequestUrgency.STANDARD -> BluePrimary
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
    onDismissBanner: () -> Unit,
    onOpenSheltersClick: () -> Unit,
    onOpenHotlinesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStatus by remember { mutableStateOf<RequestStatus?>(null) }
    var selectedTier by remember { mutableStateOf<PriorityTier?>(null) }
    var groupByTier by remember { mutableStateOf(true) }
    var showNewDialog by remember(openRequestDialogInitially) { mutableStateOf(openRequestDialogInitially) }
    var editingPriorityRequest by remember { mutableStateOf<ReliefRequest?>(null) }

    val baseFiltered = uiState.requests
        .filter { selectedStatus == null || it.status == selectedStatus }
        .filter { selectedTier == null || it.priorityTier == selectedTier }
        .sortedWith(
            compareByDescending<ReliefRequest> { it.priorityScore }
                .thenByDescending { it.urgency.weight }
                .thenByDescending { it.importance.weight }
        )

    val p1Count = uiState.requests.count { it.priorityTier == PriorityTier.P1 && it.status != RequestStatus.RESOLVED }
    val p2Count = uiState.requests.count { it.priorityTier == PriorityTier.P2 && it.status != RequestStatus.RESOLVED }
    val p3Count = uiState.requests.count { it.priorityTier == PriorityTier.P3 && it.status != RequestStatus.RESOLVED }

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
                            text = "Ranked by urgency & importance",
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

            // Blue & White Urgency x Importance Matrix Summary Card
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
                                    text = "Priority Matrix Queue",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Tap a tier to filter active requests",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDBEAFE)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { groupByTier = !groupByTier },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (groupByTier) Icons.Rounded.ViewAgenda else Icons.AutoMirrored.Rounded.ViewList,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (groupByTier) "Grouped" else "Ranked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TierSummaryTile(
                                code = "P1",
                                label = "Immediate",
                                count = p1Count,
                                accent = StatusCritical,
                                selected = selectedTier == PriorityTier.P1,
                                onClick = {
                                    selectedTier = if (selectedTier == PriorityTier.P1) null else PriorityTier.P1
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TierSummaryTile(
                                code = "P2",
                                label = "Urgent",
                                count = p2Count,
                                accent = StatusWarning,
                                selected = selectedTier == PriorityTier.P2,
                                onClick = {
                                    selectedTier = if (selectedTier == PriorityTier.P2) null else PriorityTier.P2
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TierSummaryTile(
                                code = "P3",
                                label = "Scheduled",
                                count = p3Count,
                                accent = BluePrimary,
                                selected = selectedTier == PriorityTier.P3,
                                onClick = {
                                    selectedTier = if (selectedTier == PriorityTier.P3) null else PriorityTier.P3
                                },
                                modifier = Modifier.weight(1f)
                            )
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

            // Status Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatus == null,
                            onClick = { selectedStatus = null },
                            label = { Text("All (${uiState.requests.size})") }
                        )
                    }
                    items(RequestStatus.entries) { status ->
                        val count = uiState.requests.count { it.status == status }
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text("${status.label} ($count)") }
                        )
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
            } else if (groupByTier) {
                PriorityTier.entries.forEach { tier ->
                    val tierRequests = baseFiltered.filter { it.priorityTier == tier }
                    if (tierRequests.isNotEmpty()) {
                        item(key = "header_${tier.name}") {
                            PriorityLaneHeader(tier = tier, count = tierRequests.size)
                        }
                        items(tierRequests, key = { it.id }) { request ->
                            PrioritizedRequestCard(
                                request = request,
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
private fun TierSummaryTile(
    code: String,
    label: String,
    count: Int,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color.White else Color.White.copy(alpha = 0.14f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else Color.White.copy(alpha = 0.28f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else Color.White
            )
            Text(
                text = "$code · $label",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onSurface else Color(0xFFEFF6FF),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PriorityLaneHeader(tier: PriorityTier, count: Int) {
    val accent = tierColor(tier)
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
                    .size(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(accent)
            )
            Column {
                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = tier.subtitle,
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
private fun PrioritizedRequestCard(
    request: ReliefRequest,
    onAdjustPriority: () -> Unit,
    onDispatch: () -> Unit,
    onResolve: () -> Unit
) {
    val tColor = tierColor(request.priorityTier)
    val uColor = urgencyColor(request.urgency)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(178.dp)
                    .background(tColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top Row: Tier + Priority Score + Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = tColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = request.priorityTier.code,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = tColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Score ${request.priorityScore}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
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

                // Urgency & Importance Matrix Pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RequestUrgency.entries.forEach { level ->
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Relief Request") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    onValueChange = { title = it },
                    label = { Text("Request summary") },
                    placeholder = { Text("e.g., Drinking water needed") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location / landmark") },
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
                onClick = { onSubmit(category, title, location, notes) },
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
