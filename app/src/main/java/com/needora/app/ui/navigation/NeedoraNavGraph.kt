package com.needora.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.needora.app.ui.screens.BookingsScreen
import com.needora.app.ui.screens.ExploreScreen
import com.needora.app.ui.screens.HomeScreen
import com.needora.app.ui.screens.ProfileScreen
import com.needora.app.ui.screens.ServiceDetailScreen
import com.needora.app.ui.viewmodel.NeedoraViewModel

sealed class NeedoraRoute(val route: String) {
    data object Home : NeedoraRoute("home")
    data object Explore : NeedoraRoute("explore")
    data object Bookings : NeedoraRoute("bookings")
    data object Profile : NeedoraRoute("profile")
    data object ServiceDetail : NeedoraRoute("service/{serviceId}") {
        fun createRoute(serviceId: String) = "service/$serviceId"
    }
}

private data class BottomNavItem(
    val route: NeedoraRoute,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(NeedoraRoute.Home, "Home", Icons.Rounded.Home),
    BottomNavItem(NeedoraRoute.Explore, "Explore", Icons.Rounded.Explore),
    BottomNavItem(NeedoraRoute.Bookings, "Bookings", Icons.Rounded.CalendarMonth),
    BottomNavItem(NeedoraRoute.Profile, "Profile", Icons.Rounded.Person)
)

@Composable
fun NeedoraApp(viewModel: NeedoraViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.route.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (item.route == NeedoraRoute.Bookings && uiState.upcomingBookingsCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(uiState.upcomingBookingsCount.toString())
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
                    onCategoryClick = { categoryId ->
                        viewModel.setCategoryFilter(categoryId)
                        navController.navigate(NeedoraRoute.Explore.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onSearchBarClick = {
                        navController.navigate(NeedoraRoute.Explore.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onSeeAllClick = {
                        viewModel.setCategoryFilter(null)
                        navController.navigate(NeedoraRoute.Explore.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onServiceClick = { serviceId ->
                        navController.navigate(NeedoraRoute.ServiceDetail.createRoute(serviceId))
                    },
                    onFavoriteClick = viewModel::toggleFavorite
                )
            }

            composable(NeedoraRoute.Explore.route) {
                ExploreScreen(
                    uiState = uiState,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategorySelected = viewModel::setCategoryFilter,
                    onSortSelected = viewModel::updateSortOption,
                    onServiceClick = { serviceId ->
                        navController.navigate(NeedoraRoute.ServiceDetail.createRoute(serviceId))
                    },
                    onFavoriteClick = viewModel::toggleFavorite
                )
            }

            composable(NeedoraRoute.Bookings.route) {
                BookingsScreen(
                    uiState = uiState,
                    onCancelBooking = viewModel::cancelBooking,
                    onRebookClick = { booking ->
                        viewModel.rebookService(booking)
                    },
                    onDismissConfirmation = viewModel::clearLastBookedBanner
                )
            }

            composable(NeedoraRoute.Profile.route) {
                ProfileScreen(
                    uiState = uiState,
                    onToggleDarkTheme = viewModel::toggleDarkTheme
                )
            }

            composable(
                route = NeedoraRoute.ServiceDetail.route,
                arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
            ) { entry ->
                val serviceId = entry.arguments?.getString("serviceId").orEmpty()
                val service = viewModel.getServiceById(serviceId)
                if (service != null) {
                    val category = uiState.categories.find { it.id == service.categoryId }
                    ServiceDetailScreen(
                        service = service,
                        category = category,
                        address = uiState.profile.primaryAddress,
                        isFavorite = service.id in uiState.favoriteServiceIds,
                        onBackClick = { navController.popBackStack() },
                        onFavoriteClick = { viewModel.toggleFavorite(service.id) },
                        onConfirmBooking = { dateLabel, timeSlot ->
                            viewModel.createBooking(service, dateLabel, timeSlot)
                            navController.navigate(NeedoraRoute.Bookings.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = false
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    }
}
