package com.needora.app.ui.navigation

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.needora.app.model.ReliefCategory
import com.needora.app.ui.screens.ActivitiesScreen
import com.needora.app.ui.screens.AlertDetailScreen
import com.needora.app.ui.screens.AlertsScreen
import com.needora.app.ui.screens.ChecklistScreen
import com.needora.app.ui.screens.DisasterCategoryDetailScreen
import com.needora.app.ui.screens.HelpScreen
import com.needora.app.ui.screens.HomeScreen
import com.needora.app.ui.screens.LearnScreen
import com.needora.app.ui.screens.InAppNotificationBanner
import com.needora.app.ui.screens.NotificationsScreen
import com.needora.app.ui.screens.ProfileScreen
import com.needora.app.ui.screens.QuizScreen
import com.needora.app.ui.screens.ReliefBoardScreen
import com.needora.app.ui.screens.ReliefRequestDetailScreen
import com.needora.app.ui.screens.ReliefRequestFormScreen
import com.needora.app.ui.screens.ShelterDetailScreen
import com.needora.app.ui.screens.SheltersScreen
import com.needora.app.ui.viewmodel.NeedoraViewModel

sealed class NeedoraRoute(val route: String) {
    data object Home : NeedoraRoute("home")
    data object ReliefBoard : NeedoraRoute("relief_board")
    data object Learn : NeedoraRoute("learn")
    data object Activities : NeedoraRoute("activities")
    data object Profile : NeedoraRoute("profile")
    data object Alerts : NeedoraRoute("alerts")
    data object Shelters : NeedoraRoute("shelters")
    data object Help : NeedoraRoute("help")
    data object Checklist : NeedoraRoute("checklist")
    data object Notifications : NeedoraRoute("notifications")
    data object ReliefRequestForm : NeedoraRoute("relief_form?category={category}&requestId={requestId}") {
        fun createRoute(category: ReliefCategory = ReliefCategory.MEDICAL) =
            "relief_form?category=${category.name}&requestId="
        fun editRoute(requestId: String) =
            "relief_form?category=${ReliefCategory.MEDICAL.name}&requestId=$requestId"
    }
    data object ReliefRequestDetail : NeedoraRoute("relief_detail/{requestId}") {
        fun createRoute(requestId: String) = "relief_detail/$requestId"
    }
    data object AlertDetail : NeedoraRoute("alert/{alertId}") {
        fun createRoute(alertId: String) = "alert/$alertId"
    }
    data object ShelterDetail : NeedoraRoute("shelter/{shelterId}") {
        fun createRoute(shelterId: String) = "shelter/$shelterId"
    }
    data object DisasterCategoryDetail : NeedoraRoute("disaster/{categoryId}") {
        fun createRoute(categoryId: String) = "disaster/$categoryId"
    }
    data object Quiz : NeedoraRoute("quiz/{quizId}") {
        fun createRoute(quizId: String) = "quiz/$quizId"
    }
}

data class BottomNavItem(
    val route: NeedoraRoute,
    val label: String,
    val icon: ImageVector
)

val needoraBottomNavItems: List<BottomNavItem> = listOf(
    BottomNavItem(NeedoraRoute.Home, "Home", Icons.Rounded.Home),
    BottomNavItem(NeedoraRoute.ReliefBoard, "Relief Board", Icons.Rounded.VolunteerActivism),
    BottomNavItem(NeedoraRoute.Learn, "Learn", Icons.AutoMirrored.Rounded.MenuBook),
    BottomNavItem(NeedoraRoute.Activities, "Activities", Icons.Rounded.History),
    BottomNavItem(NeedoraRoute.Profile, "Profile", Icons.Rounded.Person)
)

@Composable
fun NeedoraApp(
    viewModel: NeedoraViewModel,
    onReplayOnboarding: () -> Unit = {},
    onResetSavedProgress: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    var helpInitialTab by remember { mutableIntStateOf(0) }
    var openReliefDialog by remember { mutableStateOf(false) }

    val showBottomBar = needoraBottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route.route } == true
    }

    val navigateTab: (NeedoraRoute) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val dialNumber: (String) -> Unit = { number ->
        val intent = Intent(Intent.ACTION_DIAL, "tel:$number".toUri())
        runCatching { context.startActivity(intent) }
    }

    val openNotificationTarget: (String?) -> Unit = { targetKey ->
        when {
            targetKey == null -> Unit
            targetKey.startsWith("alert:") -> {
                val id = targetKey.removePrefix("alert:")
                if (viewModel.getAlertById(id) != null) {
                    navController.navigate(NeedoraRoute.AlertDetail.createRoute(id))
                } else {
                    navController.navigate(NeedoraRoute.Alerts.route)
                }
            }
            targetKey.startsWith("request:") -> {
                val id = targetKey.removePrefix("request:")
                if (viewModel.getRequestById(id) != null) {
                    navController.navigate(NeedoraRoute.ReliefRequestDetail.createRoute(id))
                } else {
                    navigateTab(NeedoraRoute.ReliefBoard)
                }
            }
            targetKey.startsWith("quiz:") -> {
                val id = targetKey.removePrefix("quiz:")
                if (viewModel.getQuizById(id) != null) {
                    navController.navigate(NeedoraRoute.Quiz.createRoute(id))
                } else {
                    navigateTab(NeedoraRoute.Activities)
                }
            }
            targetKey == "checklist" ->
                navController.navigate(NeedoraRoute.Checklist.route)
            targetKey == "shelters" ->
                navController.navigate(NeedoraRoute.Shelters.route)
        }
    }

    LaunchedEffect(uiState.activeBannerNotification?.id) {
        if (uiState.activeBannerNotification != null) {
            delay(4200)
            viewModel.dismissBannerNotification()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    needoraBottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true

                        val badgeCount = when (item.route) {
                            NeedoraRoute.ReliefBoard -> uiState.activeRequestsCount
                            NeedoraRoute.Activities -> uiState.criticalAlertsCount
                            else -> 0
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (item.route == NeedoraRoute.ReliefBoard) {
                                    openReliefDialog = false
                                }
                                navigateTab(item.route)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            icon = {
                                if (badgeCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(badgeCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(item.icon, contentDescription = item.label)
                                    }
                                } else {
                                    Icon(item.icon, contentDescription = item.label)
                                }
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NeedoraRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NeedoraRoute.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onQuickActionClick = { actionId ->
                        when (actionId) {
                            "sos" -> navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.RESCUE))
                            "medical" -> navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.MEDICAL))
                            "water" -> navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.FOOD_WATER))
                            "power" -> navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.POWER))
                            "requests" -> {
                                openReliefDialog = false
                                navigateTab(NeedoraRoute.ReliefBoard)
                            }
                            "shelters" -> navController.navigate(NeedoraRoute.Shelters.route)
                            "alerts" -> navController.navigate(NeedoraRoute.Alerts.route)
                            "firstaid" -> {
                                helpInitialTab = 1
                                navController.navigate(NeedoraRoute.Help.route)
                            }
                            "guides" -> navController.navigate(NeedoraRoute.Checklist.route)
                            else -> navController.navigate(NeedoraRoute.Alerts.route)
                        }
                    },
                    onSeeAllAlertsClick = { navController.navigate(NeedoraRoute.Alerts.route) },
                    onSeeAllSheltersClick = { navController.navigate(NeedoraRoute.Shelters.route) },
                    onAlertClick = { alertId ->
                        navController.navigate(NeedoraRoute.AlertDetail.createRoute(alertId))
                    },
                    onShelterClick = { shelterId ->
                        navController.navigate(NeedoraRoute.ShelterDetail.createRoute(shelterId))
                    },
                    onCategoryClick = { categoryId ->
                        viewModel.markCategoryReviewed(categoryId)
                        navController.navigate(NeedoraRoute.DisasterCategoryDetail.createRoute(categoryId))
                    },
                    onGuideRead = viewModel::markGuideRead,
                    onBookmarkShelterClick = viewModel::toggleSavedShelter,
                    onRequestClick = { requestId ->
                        navController.navigate(NeedoraRoute.ReliefRequestDetail.createRoute(requestId))
                    },
                    onNotificationsClick = {
                        navController.navigate(NeedoraRoute.Notifications.route)
                    },
                    onProfileClick = { navigateTab(NeedoraRoute.Profile) },
                    onSosClick = {
                        navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.MEDICAL))
                    }
                )
            }

            composable(NeedoraRoute.ReliefBoard.route) {
                ReliefBoardScreen(
                    uiState = uiState,
                    openRequestDialogInitially = openReliefDialog,
                    onOpenRequestForm = {
                        navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.MEDICAL))
                    },
                    onSubmitRequest = { category, title, location, notes, count ->
                        viewModel.submitReliefRequest(category, title, location, notes, count)
                        openReliefDialog = false
                    },
                    onMarkResolved = viewModel::markRequestResolved,
                    onUpdateStatus = viewModel::updateRequestStatus,
                    onUpdatePriority = viewModel::updateRequestPriority,
                    onRequestClick = { requestId ->
                        navController.navigate(NeedoraRoute.ReliefRequestDetail.createRoute(requestId))
                    },
                    onDismissBanner = viewModel::dismissLastRequestBanner,
                    onOpenSheltersClick = { navController.navigate(NeedoraRoute.Shelters.route) },
                    onOpenHotlinesClick = {
                        helpInitialTab = 1
                        navController.navigate(NeedoraRoute.Help.route)
                    }
                )
            }

            composable(NeedoraRoute.Learn.route) {
                LearnScreen(
                    uiState = uiState,
                    onTogglePreparedness = viewModel::togglePreparednessItem,
                    onGuideRead = viewModel::markGuideRead,
                    onCategoryClick = { categoryId ->
                        viewModel.markCategoryReviewed(categoryId)
                        navController.navigate(NeedoraRoute.DisasterCategoryDetail.createRoute(categoryId))
                    },
                    onOpenFullChecklistClick = {
                        navController.navigate(NeedoraRoute.Checklist.route)
                    },
                    onOpenQuizzesClick = {
                        navigateTab(NeedoraRoute.Activities)
                    }
                )
            }

            composable(NeedoraRoute.Activities.route) {
                ActivitiesScreen(
                    uiState = uiState,
                    onQuizClick = { quizId ->
                        navController.navigate(NeedoraRoute.Quiz.createRoute(quizId))
                    },
                    onDrillAttempt = viewModel::recordDrillAttempt,
                    onActivityCompleted = viewModel::markActivityCompleted,
                    onOpenChecklistClick = {
                        navController.navigate(NeedoraRoute.Checklist.route)
                    },
                    onAlertClick = { alertId ->
                        navController.navigate(NeedoraRoute.AlertDetail.createRoute(alertId))
                    },
                    onShelterClick = { shelterId ->
                        navController.navigate(NeedoraRoute.ShelterDetail.createRoute(shelterId))
                    },
                    onRequestsClick = {
                        openReliefDialog = false
                        navigateTab(NeedoraRoute.ReliefBoard)
                    },
                    onRequestClick = { requestId ->
                        navController.navigate(NeedoraRoute.ReliefRequestDetail.createRoute(requestId))
                    }
                )
            }

            composable(NeedoraRoute.Profile.route) {
                ProfileScreen(
                    uiState = uiState,
                    onToggleDarkTheme = viewModel::toggleDarkTheme,
                    onReplayOnboarding = onReplayOnboarding,
                    onResetSavedProgress = onResetSavedProgress,
                    onUpdateProfileDetails = viewModel::updateProfileDetails,
                    onOpenActivitiesClick = { navigateTab(NeedoraRoute.Activities) },
                    onOpenChecklistClick = { navController.navigate(NeedoraRoute.Checklist.route) },
                    onLogout = onLogout,
                    onBackClick = { navController.popBackStack() },
                    showBackButton = false
                )
            }

            composable(NeedoraRoute.Alerts.route) {
                AlertsScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateAlertSearchQuery,
                    onSeveritySelected = viewModel::selectSeverityFilter,
                    onAlertClick = { alertId ->
                        navController.navigate(NeedoraRoute.AlertDetail.createRoute(alertId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NeedoraRoute.Shelters.route) {
                SheltersScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateShelterSearchQuery,
                    onFilterSelected = viewModel::selectShelterFilter,
                    onBookmarkClick = viewModel::toggleSavedShelter,
                    onShelterClick = { shelterId ->
                        navController.navigate(NeedoraRoute.ShelterDetail.createRoute(shelterId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NeedoraRoute.Help.route) {
                HelpScreen(
                    uiState = uiState,
                    initialTab = helpInitialTab,
                    openRequestDialogInitially = false,
                    onSubmitRequest = viewModel::submitReliefRequest,
                    onMarkResolved = viewModel::markRequestResolved,
                    onDismissBanner = viewModel::dismissLastRequestBanner,
                    onCallNumber = dialNumber,
                    onTogglePreparedness = viewModel::togglePreparednessItem,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NeedoraRoute.Checklist.route) {
                ChecklistScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onToggleItem = viewModel::togglePreparednessItem,
                    onAddItem = { title, subtitle, group ->
                        viewModel.addChecklistItem(title, subtitle, group)
                    },
                    onRemoveCustomItem = viewModel::removeCustomChecklistItem,
                    onMarkAll = viewModel::markAllChecklistItems,
                    onReset = viewModel::resetChecklist
                )
            }

            composable(NeedoraRoute.Notifications.route) {
                NotificationsScreen(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onNotificationClick = { notification ->
                        viewModel.markNotificationRead(notification.id)
                        openNotificationTarget(notification.targetKey)
                    },
                    onMarkAllRead = viewModel::markAllNotificationsRead,
                    onDeleteNotification = viewModel::deleteNotification,
                    onSendReminderClick = { viewModel.sendPreparednessReminder() }
                )
            }

            composable(
                route = NeedoraRoute.AlertDetail.route,
                arguments = listOf(navArgument("alertId") { type = NavType.StringType })
            ) { entry ->
                val alertId = entry.arguments?.getString("alertId").orEmpty()
                val alert = viewModel.getAlertById(alertId)
                if (alert != null) {
                    AlertDetailScreen(
                        alert = alert,
                        onBackClick = { navController.popBackStack() },
                        onFindShelterClick = { navController.navigate(NeedoraRoute.Shelters.route) }
                    )
                } else {
                    MissingContentFallback(
                        title = "Alert unavailable",
                        message = "This alert may have been cleared or expired.",
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = NeedoraRoute.ShelterDetail.route,
                arguments = listOf(navArgument("shelterId") { type = NavType.StringType })
            ) { entry ->
                val shelterId = entry.arguments?.getString("shelterId").orEmpty()
                val shelter = viewModel.getShelterById(shelterId)
                if (shelter != null) {
                    ShelterDetailScreen(
                        shelter = shelter,
                        isSaved = shelter.id in uiState.savedShelterIds,
                        onBackClick = { navController.popBackStack() },
                        onBookmarkClick = { viewModel.toggleSavedShelter(shelter.id) },
                        onCallClick = dialNumber,
                        onReserveSpotClick = {
                            viewModel.submitReliefRequest(
                                category = ReliefCategory.SHELTER,
                                title = "Shelter spot at ${shelter.name}",
                                location = shelter.address,
                                notes = "Checking in via Needora for available safe shelter bed.",
                                peopleCount = 1
                            )
                            openReliefDialog = false
                            navigateTab(NeedoraRoute.ReliefBoard)
                        }
                    )
                } else {
                    MissingContentFallback(
                        title = "Shelter unavailable",
                        message = "We couldn't find that shelter right now.",
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = NeedoraRoute.ReliefRequestForm.route,
                arguments = listOf(
                    navArgument("category") {
                        type = NavType.StringType
                        defaultValue = ReliefCategory.MEDICAL.name
                    },
                    navArgument("requestId") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { entry ->
                val catName = entry.arguments?.getString("category")
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val editingRequest = if (requestId.isNotEmpty()) viewModel.getRequestById(requestId) else null
                val initialCategory = editingRequest?.category
                    ?: ReliefCategory.entries.firstOrNull { it.name == catName }
                    ?: ReliefCategory.MEDICAL
                ReliefRequestFormScreen(
                    uiState = uiState,
                    initialCategory = initialCategory,
                    editingRequest = editingRequest,
                    onBackClick = { navController.popBackStack() },
                    onSubmit = { category, title, location, notes, count, name, phone, urgency ->
                        val importance = when (category) {
                            ReliefCategory.RESCUE -> com.needora.app.model.RequestImportance.LIFE_SAFETY
                            ReliefCategory.MEDICAL -> com.needora.app.model.RequestImportance.ESSENTIAL
                            ReliefCategory.SHELTER, ReliefCategory.FOOD_WATER -> com.needora.app.model.RequestImportance.IMPORTANT
                            ReliefCategory.POWER -> com.needora.app.model.RequestImportance.SUPPORT
                        }
                        if (editingRequest != null) {
                            viewModel.updateReliefRequest(
                                requestId = editingRequest.id,
                                category = category,
                                title = title,
                                location = location,
                                notes = notes,
                                peopleCount = count,
                                requesterName = name,
                                contactPhone = phone,
                                urgency = urgency,
                                importance = importance
                            )
                            navController.popBackStack()
                        } else {
                            viewModel.submitReliefRequest(
                                category = category,
                                title = title,
                                location = location,
                                notes = notes,
                                peopleCount = count,
                                requesterName = name,
                                contactPhone = phone,
                                urgency = urgency,
                                importance = importance
                            )
                            navController.popBackStack()
                            navigateTab(NeedoraRoute.ReliefBoard)
                        }
                    }
                )
            }

            composable(
                route = NeedoraRoute.ReliefRequestDetail.route,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType })
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val request = uiState.requests.find { it.id == requestId }
                if (request != null) {
                    ReliefRequestDetailScreen(
                        request = request,
                        onBackClick = { navController.popBackStack() },
                        onEditClick = {
                            navController.navigate(NeedoraRoute.ReliefRequestForm.editRoute(request.id))
                        },
                        onDeleteClick = {
                            viewModel.deleteReliefRequest(request.id)
                            navController.popBackStack()
                        },
                        onStatusChange = { newStatus ->
                            viewModel.updateRequestStatus(request.id, newStatus)
                        },
                        onCallRequester = dialNumber
                    )
                } else {
                    MissingContentFallback(
                        title = "Request removed",
                        message = "This relief request is no longer on the board.",
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = NeedoraRoute.Quiz.route,
                arguments = listOf(navArgument("quizId") { type = NavType.StringType })
            ) { entry ->
                val quizId = entry.arguments?.getString("quizId").orEmpty()
                val quiz = viewModel.getQuizById(quizId)
                if (quiz != null) {
                    QuizScreen(
                        quiz = quiz,
                        onBackClick = { navController.popBackStack() },
                        onQuizCompleted = { correct, total, answers ->
                            viewModel.recordQuizResult(quiz.id, correct, total, answers)
                        }
                    )
                } else {
                    MissingContentFallback(
                        title = "Quiz unavailable",
                        message = "We couldn't load that quiz. Please return and try again.",
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            composable(
                route = NeedoraRoute.DisasterCategoryDetail.route,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { entry ->
                val categoryId = entry.arguments?.getString("categoryId").orEmpty()
                val category = viewModel.getDisasterCategoryById(categoryId)
                if (category != null) {
                    DisasterCategoryDetailScreen(
                        category = category,
                        onBackClick = { navController.popBackStack() },
                        onCallHelpline = dialNumber,
                        onRequestHelpClick = {
                            navController.navigate(NeedoraRoute.ReliefRequestForm.createRoute(ReliefCategory.RESCUE))
                        }
                    )
                } else {
                    MissingContentFallback(
                        title = "Guide unavailable",
                        message = "That disaster category could not be found.",
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }
        }
    }

        val banner = uiState.activeBannerNotification
        AnimatedVisibility(
            visible = banner != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            if (banner != null) {
                InAppNotificationBanner(
                    notification = banner,
                    onTap = {
                        viewModel.markNotificationRead(banner.id)
                        viewModel.dismissBannerNotification()
                        openNotificationTarget(banner.targetKey)
                    },
                    onDismiss = viewModel::dismissBannerNotification
                )
            }
        }
    }
}

@Composable
private fun MissingContentFallback(
    title: String,
    message: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onBackClick) {
            Text("Go Back")
        }
    }
}
