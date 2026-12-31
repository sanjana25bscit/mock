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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.needora.app.BuildConfig
import com.needora.app.data.AuthValidator
import com.needora.app.model.NeedoraUiState
import com.needora.app.ui.components.SectionHeader
import com.needora.app.ui.theme.BlueBright
import com.needora.app.ui.theme.BlueDeep
import com.needora.app.ui.theme.BlueMid
import com.needora.app.ui.theme.BluePrimary
import com.needora.app.ui.theme.StatusSafe
import com.needora.app.ui.theme.StatusWarning

private data class CompletedItemRow(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val accent: Color,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: NeedoraUiState,
    onToggleDarkTheme: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onResetSavedProgress: () -> Unit = {},
    onUpdateProfileDetails: (
        name: String,
        phone: String,
        primaryAddress: String,
        bloodGroup: String,
        emergencyContactName: String,
        emergencyContactPhone: String
    ) -> Unit = { _, _, _, _, _, _ -> },
    onOpenActivitiesClick: () -> Unit = {},
    onOpenChecklistClick: () -> Unit = {},
    onLogout: () -> Unit,
    onBackClick: () -> Unit,
    showBackButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }

    val animatedOverall by animateFloatAsState(
        targetValue = uiState.overallCompletionPercent / 100f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "profile_overall_ring"
    )

    val initials = uiState.profile.name
        .split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .ifBlank { "N" }

    val completedItems = remember(
        uiState.quizResults,
        uiState.completedActivityIds,
        uiState.readGuideIds,
        uiState.reviewedCategoryIds,
        uiState.quizzes,
        uiState.preparednessActivities,
        uiState.preparednessResources,
        uiState.disasterCategories
    ) {
        buildList {
            uiState.quizzes.forEach { quiz ->
                val result = uiState.quizResults[quiz.id]
                if (result != null) {
                    add(
                        CompletedItemRow(
                            id = "cmp_q_${quiz.id}",
                            title = quiz.title,
                            subtitle = "Quiz · ${result.correctCount}/${result.totalCount} correct (${result.percentage}%)",
                            badge = result.statusLabel,
                            accent = if (result.passed) StatusSafe else StatusWarning,
                            icon = Icons.Rounded.Quiz
                        )
                    )
                }
            }
            uiState.preparednessActivities.filter { it.id in uiState.completedActivityIds }.forEach { drill ->
                add(
                    CompletedItemRow(
                        id = "cmp_d_${drill.id}",
                        title = drill.title,
                        subtitle = "Preparedness drill · ${drill.category}",
                        badge = "+${drill.points} XP",
                        accent = StatusSafe,
                        icon = Icons.Rounded.EmojiEvents
                    )
                )
            }
            uiState.preparednessResources.filter { it.id in uiState.readGuideIds }.forEach { guide ->
                add(
                    CompletedItemRow(
                        id = "cmp_g_${guide.id}",
                        title = guide.title,
                        subtitle = "Safety guide · ${guide.category}",
                        badge = "Read",
                        accent = BluePrimary,
                        icon = Icons.AutoMirrored.Rounded.MenuBook
                    )
                )
            }
            uiState.disasterCategories.filter { it.id in uiState.reviewedCategoryIds }.forEach { cat ->
                add(
                    CompletedItemRow(
                        id = "cmp_c_${cat.id}",
                        title = "${cat.name} Safety Playbook",
                        subtitle = "Disaster guide · ${cat.riskBadge}",
                        badge = "Reviewed",
                        accent = Color(0xFF0284C7),
                        icon = Icons.Rounded.Shield
                    )
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Progress") },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit profile")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Blue & White Profile Hero Card with Completion Ring
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(colors = listOf(BlueDeep, BlueMid, BlueBright)))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = uiState.profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = uiState.profile.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFDBEAFE)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "${uiState.performanceSummaryLabel} · ${uiState.awarenessScoreXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Compact Overall Progress Ring
                        Box(
                            modifier = Modifier.size(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 6.dp.toPx()
                                drawArc(
                                    color = Color.White.copy(alpha = 0.24f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = Color.White,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedOverall,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${uiState.overallCompletionPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // 2. Quick Stat Tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = "Requests",
                        value = uiState.requests.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Saved Shelters",
                        value = uiState.savedShelterIds.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = "Completed",
                        value = completedItems.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Saved Progress Breakdown Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text("Saved progress", style = MaterialTheme.typography.titleMedium)
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = StatusSafe.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Saved locally",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusSafe,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        ProgressRow(
                            label = "Safety quizzes",
                            detail = "${uiState.completedQuizzesCount}/${uiState.quizzes.size} done · ${uiState.overallQuizAccuracyPercent}% accuracy",
                            fraction = if (uiState.quizzes.isEmpty()) 0f
                            else uiState.completedQuizzesCount.toFloat() / uiState.quizzes.size,
                            color = BluePrimary
                        )
                        ProgressRow(
                            label = "Preparedness drills",
                            detail = "${uiState.completedActivityIds.size}/${uiState.preparednessActivities.size} passed · ${uiState.totalActivityPoints} XP",
                            fraction = if (uiState.preparednessActivities.isEmpty()) 0f
                            else uiState.completedActivityIds.size.toFloat() / uiState.preparednessActivities.size,
                            color = Color(0xFF0284C7)
                        )
                        ProgressRow(
                            label = "Guides & playbooks",
                            detail = "${uiState.completedLearningModulesCount}/${uiState.totalLearningModulesCount} reviewed",
                            fraction = uiState.learningProgressPercent / 100f,
                            color = Color(0xFF2563EB)
                        )
                        ProgressRow(
                            label = "Emergency go-bag",
                            detail = "${uiState.completedChecklistCount}/${uiState.totalChecklistCount} packed",
                            fraction = uiState.preparednessProgress,
                            color = StatusSafe
                        )
                    }
                }
            }

            // 4. Completed Activities List
            item {
                SectionHeader(
                    title = "Completed activities (${completedItems.size})",
                    actionLabel = "Practice",
                    onActionClick = onOpenActivitiesClick
                )
            }

            if (completedItems.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No completed activities yet",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Take a safety quiz, complete a drill, or read a guide to track progress here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onOpenActivitiesClick, shape = RoundedCornerShape(10.dp)) {
                                    Text("Start Quiz")
                                }
                                OutlinedButton(onClick = onOpenChecklistClick, shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Checklist")
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column {
                            completedItems.forEachIndexed { index, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(item.accent.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null,
                                            tint = item.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = item.accent.copy(alpha = 0.12f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = item.accent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = item.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = item.accent
                                            )
                                        }
                                    }
                                }
                                if (index != completedItems.lastIndex) {
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }

            // 5. User Details & Safety ID Card
            item {
                SectionHeader(
                    title = "User details & Safety ID",
                    actionLabel = "Edit",
                    onActionClick = { showEditProfileDialog = true }
                )
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        ProfileInfoRow(
                            icon = Icons.Rounded.Email,
                            title = "Email",
                            value = uiState.profile.email
                        )
                        HorizontalDivider()
                        ProfileInfoRow(
                            icon = Icons.Rounded.Phone,
                            title = "Phone number",
                            value = uiState.profile.phone
                        )
                        HorizontalDivider()
                        ProfileInfoRow(
                            icon = Icons.Rounded.LocationOn,
                            title = "Home location",
                            value = uiState.profile.primaryAddress
                        )
                        HorizontalDivider()
                        ProfileInfoRow(
                            icon = Icons.Rounded.Bloodtype,
                            title = "Blood group",
                            value = uiState.profile.bloodGroup
                        )
                        HorizontalDivider()
                        ProfileInfoRow(
                            icon = Icons.Rounded.ContactPhone,
                            title = "Emergency contact",
                            value = "${uiState.profile.emergencyContactName} · ${uiState.profile.emergencyContactPhone}"
                        )
                    }
                }
            }

            // 6. Preferences & Storage Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text("Dark mode", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Use low-light navy theme",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.isDarkTheme,
                                onCheckedChange = { onToggleDarkTheme() }
                            )
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onReplayOnboarding)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "View onboarding guide",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Review prevention, preparedness & priority tiers",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showResetProgressDialog = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column {
                                Text(
                                    text = "Reset saved progress",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Clear stored quiz scores, drills, guides & checklist",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider()
                        ProfileInfoRow(
                            icon = Icons.Rounded.Shield,
                            title = "Needora version",
                            value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · ${uiState.profile.memberSince}"
                        )
                    }
                }
            }

            // 7. Log Out Button
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Log Out", style = MaterialTheme.typography.labelLarge)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            uiState = uiState,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, address, bloodGroup, ecName, ecPhone ->
                onUpdateProfileDetails(name, phone, address, bloodGroup, ecName, ecPhone)
                showEditProfileDialog = false
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Log out of Needora?") },
            text = {
                Text(
                    "You are signed in as ${uiState.profile.email}. Your saved progress remains safely stored on this device."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Log Out", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            title = { Text("Reset all saved progress?") },
            text = {
                Text("This clears locally saved quiz results, drill completions, read guides, activity logs, and checklist items.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetProgressDialog = false
                        onResetSavedProgress()
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetProgressDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProgressRow(
    label: String,
    detail: String,
    fraction: Float,
    color: Color
) {
    val clamped = fraction.coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${(clamped * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { clamped },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    uiState: NeedoraUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(uiState.profile.name) }
    var phone by remember { mutableStateOf(uiState.profile.phone) }
    var address by remember { mutableStateOf(uiState.profile.primaryAddress) }
    var bloodGroup by remember { mutableStateOf(uiState.profile.bloodGroup) }
    var ecName by remember { mutableStateOf(uiState.profile.emergencyContactName) }
    var ecPhone by remember { mutableStateOf(uiState.profile.emergencyContactPhone) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var ecPhoneError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit User Details") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError != null) nameError = AuthValidator.validateName(it)
                    },
                    label = { Text("Full name *") },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        if (phoneError != null) phoneError = AuthValidator.validatePhone(it)
                    },
                    label = { Text("Phone number *") },
                    isError = phoneError != null,
                    supportingText = phoneError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = {
                        address = it
                        if (addressError != null) addressError = null
                    },
                    label = { Text("Home location *") },
                    isError = addressError != null,
                    supportingText = addressError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bloodGroup,
                    onValueChange = { bloodGroup = it },
                    label = { Text("Blood group") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ecName,
                    onValueChange = { ecName = it },
                    label = { Text("Emergency contact name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ecPhone,
                    onValueChange = {
                        ecPhone = it
                        if (ecPhoneError != null) ecPhoneError = null
                    },
                    label = { Text("Emergency contact phone") },
                    isError = ecPhoneError != null,
                    supportingText = ecPhoneError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nErr = AuthValidator.validateName(name)
                    val pErr = AuthValidator.validatePhone(phone)
                    val aErr = if (address.trim().length < 3) "Enter your home area or address" else null
                    val eErr = if (ecPhone.trim().isNotEmpty()) AuthValidator.validatePhone(ecPhone) else null
                    nameError = nErr
                    phoneError = pErr
                    addressError = aErr
                    ecPhoneError = eErr
                    if (nErr == null && pErr == null && aErr == null && eErr == null) {
                        onSave(name.trim(), phone.trim(), address.trim(), bloodGroup.trim(), ecName.trim(), ecPhone.trim())
                    }
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save")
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
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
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
private fun ProfileInfoRow(
    icon: ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
