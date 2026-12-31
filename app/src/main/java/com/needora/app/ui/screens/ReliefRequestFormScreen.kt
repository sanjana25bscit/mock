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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.needora.app.data.ReliefFormErrors
import com.needora.app.data.ReliefRequestValidator
import com.needora.app.model.NeedoraUiState
import com.needora.app.model.ReliefCategory
import com.needora.app.model.ReliefRequest
import com.needora.app.model.RequestUrgency
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusCritical
import com.needora.app.ui.theme.StatusWarning

private data class CategoryOptionUi(
    val category: ReliefCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

private val reliefFormCategories = listOf(
    CategoryOptionUi(
        category = ReliefCategory.MEDICAL,
        title = "Medical Help",
        subtitle = "First aid, meds & injury triage",
        icon = Icons.Rounded.LocalHospital,
        accent = Color(0xFFDC2626)
    ),
    CategoryOptionUi(
        category = ReliefCategory.SHELTER,
        title = "Shelter",
        subtitle = "Safe bed & family-friendly center",
        icon = Icons.Rounded.NightShelter,
        accent = BluePrimary
    ),
    CategoryOptionUi(
        category = ReliefCategory.FOOD_WATER,
        title = "Food & Water",
        subtitle = "Drinking water & dry ration kits",
        icon = Icons.Rounded.WaterDrop,
        accent = Color(0xFF0284C7)
    ),
    CategoryOptionUi(
        category = ReliefCategory.RESCUE,
        title = "Rescue / SOS",
        subtitle = "Immediate evacuation support",
        icon = Icons.Rounded.Sos,
        accent = StatusCritical
    ),
    CategoryOptionUi(
        category = ReliefCategory.POWER,
        title = "Power Support",
        subtitle = "Outage, downed wire & backup",
        icon = Icons.Rounded.ElectricBolt,
        accent = StatusWarning
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReliefRequestFormScreen(
    uiState: NeedoraUiState,
    initialCategory: ReliefCategory = ReliefCategory.MEDICAL,
    editingRequest: ReliefRequest? = null,
    onBackClick: () -> Unit,
    onSubmit: (
        category: ReliefCategory,
        title: String,
        location: String,
        notes: String,
        peopleCount: Int,
        requesterName: String,
        contactPhone: String,
        urgency: RequestUrgency
    ) -> Unit
) {
    val isEditMode = editingRequest != null
    var selectedCategory by remember(editingRequest?.id, initialCategory) {
        mutableStateOf(editingRequest?.category ?: initialCategory)
    }
    var urgency by remember(editingRequest?.id, initialCategory) {
        mutableStateOf(
            editingRequest?.urgency ?: when (initialCategory) {
                ReliefCategory.RESCUE -> RequestUrgency.CRITICAL
                ReliefCategory.MEDICAL -> RequestUrgency.HIGH
                ReliefCategory.SHELTER, ReliefCategory.FOOD_WATER -> RequestUrgency.MEDIUM
                ReliefCategory.POWER -> RequestUrgency.LOW
            }
        )
    }
    var requesterName by remember(editingRequest?.id) {
        mutableStateOf(editingRequest?.requesterName ?: uiState.profile.name)
    }
    var contactPhone by remember(editingRequest?.id) {
        mutableStateOf(editingRequest?.contactPhone?.ifBlank { uiState.profile.phone } ?: uiState.profile.phone)
    }
    var location by remember(editingRequest?.id) {
        mutableStateOf(editingRequest?.location ?: uiState.profile.primaryAddress)
    }
    var title by remember(editingRequest?.id) { mutableStateOf(editingRequest?.title.orEmpty()) }
    var notes by remember(editingRequest?.id) { mutableStateOf(editingRequest?.notes.orEmpty()) }
    var peopleCount by remember(editingRequest?.id) { mutableIntStateOf(editingRequest?.peopleCount ?: 1) }
    var errors by remember { mutableStateOf(ReliefFormErrors()) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val liveErrors = ReliefRequestValidator.validate(
        category = selectedCategory,
        requesterName = requesterName,
        contactPhone = contactPhone,
        location = location,
        title = title,
        peopleCount = peopleCount,
        notes = notes,
        urgency = urgency
    )

    val summaryHint = when (selectedCategory) {
        ReliefCategory.MEDICAL -> "e.g., Need insulin / first-aid dressing"
        ReliefCategory.SHELTER -> "e.g., Safe shelter for family overnight"
        ReliefCategory.FOOD_WATER -> "e.g., 10L drinking water & dry food kit"
        ReliefCategory.RESCUE -> "e.g., Stranded on ground floor due to flooding"
        ReliefCategory.POWER -> "e.g., Downed cable blocking lane"
    }

    val detailsHint = when (selectedCategory) {
        ReliefCategory.MEDICAL -> "Mention injuries, allergies, medicines, or oxygen needs..."
        ReliefCategory.SHELTER -> "Mention children, seniors, wheelchair access, or pets..."
        ReliefCategory.FOOD_WATER -> "Mention water liters, infant food, or dietary needs..."
        else -> "Any landmarks, floor number, or urgent notes..."
    }

    val validateAndSubmit: () -> Unit = {
        attemptedSubmit = true
        val result = ReliefRequestValidator.validate(
            category = selectedCategory,
            requesterName = requesterName,
            contactPhone = contactPhone,
            location = location,
            title = title,
            peopleCount = peopleCount,
            notes = notes,
            urgency = urgency
        )
        errors = result
        if (result.isValid) {
            onSubmit(
                selectedCategory,
                title.trim(),
                location.trim(),
                notes.trim(),
                peopleCount,
                requesterName.trim(),
                contactPhone.trim(),
                urgency
            )
        } else {
            scope.launch {
                listState.animateScrollToItem(0)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit ${editingRequest.id}" else "Request Relief Help") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 2.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val ready = liveErrors.isValid
                        Icon(
                            imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (ready) com.needora.app.ui.theme.StatusSafe else StatusCritical,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (ready) {
                                "All required details complete — ready to submit"
                            } else {
                                "${liveErrors.missingFields.size} required ${if (liveErrors.missingFields.size == 1) "detail" else "details"} missing: ${liveErrors.missingFields.joinToString(", ")}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ready) com.needora.app.ui.theme.StatusSafe else StatusCritical
                        )
                    }

                    Button(
                        onClick = validateAndSubmit,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 15.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEditMode) "Save Changes" else "Submit ${selectedCategory.label} Request",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (attemptedSubmit && !errors.isValid && errors.summaryMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = StatusCritical.copy(alpha = 0.09f),
                        border = BorderStroke(1.dp, StatusCritical.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = StatusCritical,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Incomplete request",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusCritical
                                )
                                Text(
                                    text = errors.summaryMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "What kind of help do you need? *",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Fields marked * are required for faster dispatch.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Type Selection Cards (Medical Help, Shelter, Food & Water, Rescue, Power)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reliefFormCategories.forEach { option ->
                        val isSelected = selectedCategory == option.category
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedCategory = option.category
                                    urgency = when (option.category) {
                                        ReliefCategory.RESCUE -> RequestUrgency.CRITICAL
                                        ReliefCategory.MEDICAL -> RequestUrgency.HIGH
                                        ReliefCategory.SHELTER, ReliefCategory.FOOD_WATER -> RequestUrgency.MEDIUM
                                        ReliefCategory.POWER -> RequestUrgency.LOW
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) option.accent.copy(alpha = 0.08f)
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.6.dp else 1.dp,
                                color = if (isSelected) option.accent else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(option.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.title,
                                        tint = option.accent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = option.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) option.accent
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Required Contact & Location Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Contact & location details", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = requesterName,
                            onValueChange = {
                                requesterName = it
                                if (errors.requesterNameError != null) {
                                    errors = errors.copy(requesterNameError = null)
                                }
                            },
                            label = { Text("Full name *") },
                            isError = errors.requesterNameError != null,
                            supportingText = errors.requesterNameError?.let { msg -> { Text(msg) } },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = formFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = {
                                contactPhone = it
                                if (errors.phoneError != null) {
                                    errors = errors.copy(phoneError = null)
                                }
                            },
                            label = { Text("Contact phone number *") },
                            isError = errors.phoneError != null,
                            supportingText = errors.phoneError?.let { msg -> { Text(msg) } },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = formFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = location,
                            onValueChange = {
                                location = it
                                if (errors.locationError != null) {
                                    errors = errors.copy(locationError = null)
                                }
                            },
                            label = { Text("Exact location / landmark *") },
                            isError = errors.locationError != null,
                            supportingText = errors.locationError?.let { msg -> { Text(msg) } },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = formFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Request Details, Urgency & People Count Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Request information", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                if (errors.titleError != null) {
                                    errors = errors.copy(titleError = null)
                                }
                            },
                            label = { Text("Brief summary *") },
                            placeholder = { Text(summaryHint) },
                            isError = errors.titleError != null,
                            supportingText = errors.titleError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = formFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Number of People Affected Stepper
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "People needing help *",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Include children & elders",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { if (peopleCount > 1) peopleCount-- },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(
                                        Icons.Rounded.Remove,
                                        contentDescription = "Decrease people",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = peopleCount.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { if (peopleCount < 50) peopleCount++ },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Increase people",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Urgency Chips
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Priority / Urgency level *", style = MaterialTheme.typography.titleSmall)
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(RequestUrgency.entries.size) { index ->
                                    val level = RequestUrgency.entries[index]
                                    FilterChip(
                                        selected = urgency == level,
                                        onClick = { urgency = level },
                                        label = { Text(level.label) }
                                    )
                                }
                            }
                        }

                        val detailsRequired = urgency == RequestUrgency.CRITICAL || selectedCategory == ReliefCategory.RESCUE
                        OutlinedTextField(
                            value = notes,
                            onValueChange = {
                                notes = it
                                if (errors.detailsError != null) {
                                    errors = errors.copy(detailsError = null)
                                }
                            },
                            label = {
                                Text(
                                    if (detailsRequired) "Situation details * (required for urgent/rescue)"
                                    else "Special needs / details (optional)"
                                )
                            },
                            placeholder = { Text(detailsHint) },
                            isError = errors.detailsError != null,
                            supportingText = errors.detailsError?.let { msg -> { Text(msg) } },
                            minLines = 3,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            colors = formFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun formFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
)
