package com.opmworkout.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.opmworkout.data.AppTab
import com.opmworkout.data.OpmAppStore
import com.opmworkout.ui.components.OpmIconDock
import com.opmworkout.ui.components.OpmToastBanner
import com.opmworkout.ui.screens.ActiveWorkoutScreen
import com.opmworkout.ui.screens.DojoTodayScreen
import com.opmworkout.ui.screens.OnboardingScreen
import com.opmworkout.ui.screens.SettingsScreen
import com.opmworkout.ui.screens.VictorySheetOverlay
import com.opmworkout.ui.screens.ZCityJourneyScreen
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import com.opmworkout.ui.theme.OpmWorkoutTheme
import kotlinx.coroutines.delay

/**
 * Root Compose Multiplatform entry point shared by Android (`MainActivity`)
 * and iOS (`MainViewController`).
 */
@Composable
fun OpmWorkoutApp(store: OpmAppStore) {
    val uiState by store.state.collectAsState()

    OpmWorkoutTheme(
        themeMode = uiState.preferences.themeMode,
        reduceMotion = uiState.preferences.reduceMotion,
    ) {
        val colors = OpmTheme.colors
        val reduceMotion = OpmTheme.reduceMotion

        // Auto-dismiss transient toast feedback after 2.6 seconds
        LaunchedEffect(uiState.transientMessage) {
            if (uiState.transientMessage != null) {
                delay(2_600L)
                store.dismissTransientMessage()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas),
        ) {
            when {
                !uiState.preferences.hasCompletedOnboarding -> {
                    OnboardingScreen(
                        state = uiState,
                        store = store,
                    )
                }

                uiState.isWorkoutScreenOpen -> {
                    ActiveWorkoutScreen(
                        state = uiState,
                        store = store,
                    )
                }

                else -> {
                    // Main 3-Tab Shell with Strictly Icon-Only Floating OpmIconDock
                    AnimatedContent(
                        targetState = uiState.currentTab,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                            } else {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                            }
                        },
                        label = "mainTabContent",
                    ) { tab ->
                        when (tab) {
                            AppTab.DOJO -> DojoTodayScreen(state = uiState, store = store)
                            AppTab.ZCITY -> ZCityJourneyScreen(state = uiState, store = store)
                            AppTab.SETTINGS -> SettingsScreen(state = uiState, store = store)
                        }
                    }

                    // Floating Strictly Icon-Only Bottom Dock (Zero text labels!)
                    OpmIconDock(
                        currentTab = uiState.currentTab,
                        onSelectTab = { store.selectTab(it) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 14.dp),
                    )
                }
            }

            // Full-screen Victory Celebration + 1-Tap Effort Check-In Overlay
            AnimatedVisibility(
                visible = uiState.victoryModal != null,
                enter = if (reduceMotion) {
                    fadeIn(tween(OpmMotion.SheetEnterMs))
                } else {
                    slideInVertically(tween(OpmMotion.SheetEnterMs)) { it / 8 } + fadeIn(tween(OpmMotion.SheetEnterMs))
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(OpmMotion.SheetExitMs))
                } else {
                    slideOutVertically(tween(OpmMotion.SheetExitMs)) { it / 8 } + fadeOut(tween(OpmMotion.SheetExitMs))
                },
            ) {
                uiState.victoryModal?.let { victory ->
                    VictorySheetOverlay(
                        victory = victory,
                        store = store,
                    )
                }
            }

            // Floating Toast Pill for lock enforcement, tips, and level changes
            AnimatedVisibility(
                visible = uiState.transientMessage != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                enter = fadeIn(tween(160)) + slideInVertically(tween(180)) { -it / 2 },
                exit = fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 2 },
            ) {
                uiState.transientMessage?.let { message ->
                    OpmToastBanner(
                        message = message,
                        onDismiss = { store.dismissTransientMessage() },
                    )
                }
            }
        }
    }
}
