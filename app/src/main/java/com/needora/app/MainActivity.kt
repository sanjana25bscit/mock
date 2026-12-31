package com.needora.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.needora.app.data.AuthManager
import com.needora.app.data.ChecklistPreferences
import com.needora.app.data.LearningProgressPreferences
import com.needora.app.data.LocalDataStore
import com.needora.app.data.OnboardingPreferences
import com.needora.app.ui.navigation.NeedoraApp
import com.needora.app.ui.screens.AuthScreen
import com.needora.app.ui.screens.NeedoraSplashScreen
import com.needora.app.ui.screens.OnboardingScreen
import com.needora.app.ui.theme.NeedoraTheme
import com.needora.app.ui.viewmodel.NeedoraViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val viewModel: NeedoraViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val onboardingPrefs = remember { OnboardingPreferences(applicationContext) }
            val checklistPrefs = remember { ChecklistPreferences(applicationContext) }
            val progressPrefs = remember { LearningProgressPreferences(applicationContext) }
            val localDataStore = remember { LocalDataStore(applicationContext) }
            val authManager = remember { AuthManager(applicationContext) }
            var storageRestored by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                val savedChecked = checklistPrefs.loadCheckedIds(uiState.checkedPreparednessIds)
                val savedCustom = checklistPrefs.loadCustomItems()
                viewModel.restoreChecklistState(savedChecked, savedCustom)

                val savedProgress = progressPrefs.load(uiState.savedShelterIds)
                viewModel.restoreSavedProgress(savedProgress)

                val savedLocalData = localDataStore.load()
                viewModel.restoreLocalData(savedLocalData)
                storageRestored = true
            }

            LaunchedEffect(storageRestored, uiState.checkedPreparednessIds, uiState.preparednessItems) {
                if (storageRestored) {
                    checklistPrefs.saveCheckedIds(uiState.checkedPreparednessIds)
                    checklistPrefs.saveCustomItems(uiState.preparednessItems)
                }
            }

            LaunchedEffect(
                storageRestored,
                uiState.profile,
                uiState.requests,
                uiState.notifications
            ) {
                if (storageRestored) {
                    localDataStore.saveProfile(uiState.profile)
                    localDataStore.saveRequests(uiState.requests)
                    localDataStore.saveNotifications(uiState.notifications)
                }
            }

            LaunchedEffect(
                storageRestored,
                uiState.quizResults,
                uiState.drillResults,
                uiState.completedActivityIds,
                uiState.readGuideIds,
                uiState.reviewedCategoryIds,
                uiState.savedShelterIds,
                uiState.userActivityLogs,
                uiState.isDarkTheme
            ) {
                if (storageRestored) {
                    progressPrefs.save(viewModel.exportProgressSnapshot())
                }
            }

            var showSplash by rememberSaveable { mutableStateOf(true) }
            var showOnboarding by rememberSaveable {
                mutableStateOf(!onboardingPrefs.isOnboardingCompleted())
            }
            var activeUser by remember { mutableStateOf(authManager.getCurrentUser()) }
            var signedOutNotice by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(activeUser) {
                activeUser?.let { user ->
                    viewModel.applyAuthenticatedUser(
                        name = user.fullName,
                        email = user.email,
                        phone = user.phone,
                        memberSince = user.memberSince
                    )
                }
            }

            val useDarkBars = showSplash || uiState.isDarkTheme
            LaunchedEffect(useDarkBars) {
                val style = if (useDarkBars) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = style,
                    navigationBarStyle = style
                )
            }

            val contentScale by animateFloatAsState(
                targetValue = if (showSplash) 0.96f else 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                label = "app_content_scale"
            )
            val contentAlpha by animateFloatAsState(
                targetValue = if (showSplash) 0f else 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                label = "app_content_alpha"
            )

            NeedoraTheme(darkTheme = uiState.isDarkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (activeUser != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = contentScale
                                    scaleY = contentScale
                                    alpha = contentAlpha
                                }
                        ) {
                            NeedoraApp(
                                viewModel = viewModel,
                                onReplayOnboarding = { showOnboarding = true },
                                onResetSavedProgress = {
                                    checklistPrefs.saveCheckedIds(emptySet())
                                    checklistPrefs.saveCustomItems(emptyList())
                                    progressPrefs.clearAll()
                                    localDataStore.clearAll()
                                    viewModel.resetAllSavedProgress()
                                },
                                onLogout = {
                                    authManager.logout()
                                    activeUser = null
                                    signedOutNotice = true
                                }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = !showSplash && !showOnboarding && activeUser == null,
                        enter = fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing)),
                        exit = fadeOut(animationSpec = tween(320, easing = FastOutSlowInEasing))
                    ) {
                        AuthScreen(
                            authManager = authManager,
                            signedOutNotice = signedOutNotice,
                            onDismissSignedOutNotice = { signedOutNotice = false },
                            onAuthenticated = { user ->
                                signedOutNotice = false
                                activeUser = user
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = !showSplash && showOnboarding,
                        enter = fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing)),
                        exit = fadeOut(animationSpec = tween(360, easing = FastOutSlowInEasing))
                    ) {
                        OnboardingScreen(
                            onFinished = {
                                onboardingPrefs.setOnboardingCompleted(true)
                                showOnboarding = false
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(
                            animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
                        ) + scaleOut(
                            targetScale = 1.07f,
                            animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
                        )
                    ) {
                        NeedoraSplashScreen(
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}
