package com.needora.app.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NightShelter
import androidx.compose.material.icons.rounded.SupportAgent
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
import com.needora.app.ui.screens.AlertDetailScreen
import com.needora.app.ui.screens.AlertsScreen
import com.needora.app.ui.screens.HelpScreen
import com.needora.app.ui.screens.HomeScreen
import com.needora.app.ui.screens.ProfileScreen
import com.needora.app.ui.screens.ShelterDetailScreen
import com.needora.app.ui.screens.SheltersScreen
import com.needora.app.ui.viewmodel.NeedoraViewModel

sealed class NeedoraRoute(val route: String) {
    data object Home : NeedoraRoute("home")
    data object Alerts : NeedoraRoute("alerts")
    data object Shelters : NeedoraRoute("shelters")
    data object Help : NeedoraRoute("help")
    data object Profile : NeedoraRoute("profile")
    data object AlertDetail : NeedoraRoute("alert/{alertId}") {
        fun createRoute(alertId: String) = "alert/$alertId"
    }
    data object ShelterDetail : NeedoraRoute("shelter/{shelterId}") {
        fun createRoute(shelterId: String) = "shelter/$shelterId"
    }
}

private data class BottomNavItem(
    val route: NeedoraRoute,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(NeedoraRoute.Home, "Home", Icons.Rounded.Home),
    BottomNavItem(NeedoraRoute.Alerts, "Alerts", Icons.Rounded.Campaign),
    BottomNavItem(NeedoraRoute.Shelters, "Shelters", Icons.Rounded.NightShelter),
    BottomNavItem(NeedoraRoute.Help, "Help", Icons.Rounded.SupportAgent)
)

@Composable
fun NeedoraApp(
    viewModel: NeedoraViewModel,
    onReplayOnboarding: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    var helpInitialTab by remember { mutableIntStateOf(0) }
    var openHelpRequestDialog by remember { mutableStateOf(false) }

    val showBottomBar = bottomNavItems.any { item ->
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
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        runCatching { context.startActivity(intent) }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true

                        val badgeCount = when (item.route) {
                            NeedoraRoute.Alerts -> uiState.criticalAlertsCount
                            NeedoraRoute.Help -> uiState.activeRequestsCount
                            else -> 0
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (item.route == NeedoraRoute.Help) {
                                    helpInitialTab = 0
                                    openHelpRequestDialog = false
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
                            label = { Text(item.label) }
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
                            "sos" -> {
                                helpInitialTab = 0
                                openHelpRequestDialog = true
                                navigateTab(NeedoraRoute.Help)
                            }
                            "requests" -> {
                                helpInitialTab = 0
                                openHelpRequestDialog = false
                                navigateTab(NeedoraRoute.Help)
                            }
                            "shelters" -> navigateTab(NeedoraRoute.Shelters)
                            "alerts" -> navigateTab(NeedoraRoute.Alerts)
                            "medical", "water", "power" -> {
                                helpInitialTab = 0
                                openHelpRequestDialog = true
                                navigateTab(NeedoraRoute.Help)
                            }
                            "firstaid" -> {
                                helpInitialTab = 1
                                openHelpRequestDialog = false
                                navigateTab(NeedoraRoute.Help)
                            }
                            "guides" -> {
                                helpInitialTab = 2
                                openHelpRequestDialog = false
                                navigateTab(NeedoraRoute.Help)
                            }
                            else -> navigateTab(NeedoraRoute.Alerts)
                        }
                    },
                    onSeeAllAlertsClick = { navigateTab(NeedoraRoute.Alerts) },
                    onSeeAllSheltersClick = { navigateTab(NeedoraRoute.Shelters) },
                    onAlertClick = { alertId ->
                        navController.navigate(NeedoraRoute.AlertDetail.createRoute(alertId))
                    },
                    onShelterClick = { shelterId ->
                        navController.navigate(NeedoraRoute.ShelterDetail.createRoute(shelterId))
                    },
                    onBookmarkShelterClick = viewModel::toggleSavedShelter,
                    onProfileClick = { navController.navigate(NeedoraRoute.Profile.route) },
                    onSosClick = {
                        helpInitialTab = 0
                        openHelpRequestDialog = true
                        navigateTab(NeedoraRoute.Help)
                    }
                )
            }

            composable(NeedoraRoute.Alerts.route) {
                AlertsScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateAlertSearchQuery,
                    onSeveritySelected = viewModel::selectSeverityFilter,
                    onAlertClick = { alertId ->
                        navController.navigate(NeedoraRoute.AlertDetail.createRoute(alertId))
                    }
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
                    }
                )
            }

            composable(NeedoraRoute.Help.route) {
                HelpScreen(
                    uiState = uiState,
                    initialTab = helpInitialTab,
                    openRequestDialogInitially = openHelpRequestDialog,
                    onSubmitRequest = { category, title, location, notes, count ->
                        viewModel.submitReliefRequest(category, title, location, notes, count)
                        openHelpRequestDialog = false
                    },
                    onMarkResolved = viewModel::markRequestResolved,
                    onDismissBanner = viewModel::dismissLastRequestBanner,
                    onCallNumber = dialNumber,
                    onTogglePreparedness = viewModel::togglePreparednessItem
                )
            }

            composable(NeedoraRoute.Profile.route) {
                ProfileScreen(
                    uiState = uiState,
                    onToggleDarkTheme = viewModel::toggleDarkTheme,
                    onReplayOnboarding = onReplayOnboarding,
                    onLogout = onLogout,
                    onBackClick = { navController.popBackStack() }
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
                        onFindShelterClick = { navigateTab(NeedoraRoute.Shelters) }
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
                            helpInitialTab = 0
                            openHelpRequestDialog = false
                            navigateTab(NeedoraRoute.Help)
                        }
                    )
                }
            }
        }
    }
}
