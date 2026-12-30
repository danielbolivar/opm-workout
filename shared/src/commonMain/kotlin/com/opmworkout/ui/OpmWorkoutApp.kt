package com.opmworkout.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.opmworkout.data.AppTab
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.VictoryModalState
import com.opmworkout.domain.ThemeMode
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.platform.PlatformBackHandler
import com.opmworkout.ui.components.DistrictDetailSheetContent
import com.opmworkout.ui.components.DojoCalendarSheetContent
import com.opmworkout.ui.components.OpmAnimatedBottomSheet
import com.opmworkout.ui.components.OpmIconDock
import com.opmworkout.ui.components.OpmToastBanner
import com.opmworkout.ui.components.RestOathSheetContent
import com.opmworkout.ui.components.StreakDetailSheetContent
import com.opmworkout.ui.screens.ActiveWorkoutScreen
import com.opmworkout.ui.screens.DojoTodayScreen
import com.opmworkout.ui.screens.OnboardingScreen
import com.opmworkout.ui.screens.SettingsScreen
import com.opmworkout.ui.screens.VictorySheetOverlay
import com.opmworkout.ui.screens.ZCityJourneyScreen
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import com.opmworkout.ui.theme.OpmWorkoutTheme
import com.opmworkout.ui.theme.ThemeRevealContainer
import com.opmworkout.ui.theme.rememberThemeRevealState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private sealed interface RootInfoSheet {
    data object RestOath : RootInfoSheet
    data object Streak : RootInfoSheet
    data object DojoCalendar : RootInfoSheet
    data class DistrictDetail(val level: WorkoutLevel) : RootInfoSheet
}

/**
 * Root Compose Multiplatform entry point shared by Android (`MainActivity`)
 * and iOS (`MainViewController`).
 */
@Composable
fun OpmWorkoutApp(store: OpmAppStore) {
    val uiState by store.state.collectAsState()
    val systemDark = isSystemInDarkTheme()
    val themeRevealState = rememberThemeRevealState()

    OpmWorkoutTheme(
        themeMode = uiState.preferences.themeMode,
        reduceMotion = uiState.preferences.reduceMotion,
    ) {
        val colors = OpmTheme.colors
        val reduceMotion = OpmTheme.reduceMotion
        val coroutineScope = rememberCoroutineScope()

        val tabs = AppTab.entries
        val pagerState = rememberPagerState(
            initialPage = uiState.currentTab.ordinal.coerceIn(0, tabs.lastIndex),
            pageCount = { tabs.size },
        )

        var activeInfoSheet by remember { mutableStateOf<RootInfoSheet?>(null) }
        var lastInfoSheet by remember { mutableStateOf<RootInfoSheet>(RootInfoSheet.Streak) }
        if (activeInfoSheet != null) {
            lastInfoSheet = activeInfoSheet!!
        }

        var lastVictoryModal by remember { mutableStateOf<VictoryModalState?>(null) }
        if (uiState.victoryModal != null) {
            lastVictoryModal = uiState.victoryModal
        }

        // Clear transient sheet if user resets progress back to onboarding
        LaunchedEffect(uiState.preferences.hasCompletedOnboarding) {
            if (!uiState.preferences.hasCompletedOnboarding) {
                activeInfoSheet = null
            }
        }

        fun navigateToTab(target: AppTab) {
            if (uiState.currentTab != target) {
                store.selectTab(target)
            }
            coroutineScope.launch {
                val targetIndex = target.ordinal
                if (pagerState.currentPage != targetIndex || pagerState.currentPageOffsetFraction != 0f) {
                    if (reduceMotion) {
                        pagerState.scrollToPage(targetIndex)
                    } else {
                        pagerState.animateScrollToPage(
                            page = targetIndex,
                            animationSpec = OpmMotion.PagerSpring,
                        )
                    }
                }
            }
        }

        fun handleThemeChange(mode: ThemeMode, tapOrigin: Offset) {
            if (mode == uiState.preferences.themeMode) return
            val targetIsDark = when (mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            themeRevealState.triggerWave(
                tapOrigin = tapOrigin,
                targetIsDark = targetIsDark,
                reduceMotion = reduceMotion,
            )
            store.setThemeMode(mode)
        }

        // Sync user horizontal swipe -> store.selectTab(...) (fires lightTick haptic once on settle)
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { settled ->
                    val settledTab = tabs.getOrElse(settled) { AppTab.DOJO }
                    if (store.state.value.currentTab != settledTab) {
                        store.selectTab(settledTab)
                    }
                }
        }

        // Sync external store tab changes (e.g., resetAllProgress) -> pagerState
        LaunchedEffect(uiState.currentTab) {
            val target = uiState.currentTab.ordinal
            if (pagerState.targetPage != target && !pagerState.isScrollInProgress) {
                if (reduceMotion) {
                    pagerState.scrollToPage(target)
                } else {
                    pagerState.animateScrollToPage(
                        page = target,
                        animationSpec = OpmMotion.PagerSpring,
                    )
                }
            }
        }

        // Auto-dismiss transient toast feedback after 2.6 seconds
        LaunchedEffect(uiState.transientMessage) {
            if (uiState.transientMessage != null) {
                delay(2_600L)
                store.dismissTransientMessage()
            }
        }

        // Priority System Back Handler (prevents accidental app exit everywhere except DOJO root!)
        val hasCompletedOnboarding = uiState.preferences.hasCompletedOnboarding
        val shouldInterceptBack = hasCompletedOnboarding && (
            activeInfoSheet != null ||
                uiState.victoryModal != null ||
                uiState.isWorkoutScreenOpen ||
                pagerState.currentPage != AppTab.DOJO.ordinal ||
                uiState.currentTab != AppTab.DOJO
            )

        PlatformBackHandler(enabled = shouldInterceptBack) {
            when {
                activeInfoSheet != null -> {
                    store.triggerLightTick()
                    activeInfoSheet = null
                }
                uiState.victoryModal != null -> {
                    store.triggerLightTick()
                    store.dismissVictoryModal()
                }
                uiState.isWorkoutScreenOpen -> {
                    store.triggerLightTick()
                    store.closeActiveSession()
                }
                pagerState.currentPage != AppTab.DOJO.ordinal || uiState.currentTab != AppTab.DOJO -> {
                    navigateToTab(AppTab.DOJO)
                }
            }
        }

        ThemeRevealContainer(
            revealState = themeRevealState,
            modifier = Modifier
                .fillMaxSize()
                .background(colors.canvas),
        ) {
            AnimatedContent(
                targetState = hasCompletedOnboarding,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(140)) togetherWith fadeOut(tween(120))
                    } else {
                        (fadeIn(tween(280, easing = FastOutSlowInEasing)) + scaleIn(tween(280), initialScale = 0.98f)) togetherWith
                            fadeOut(tween(180))
                    }
                },
                label = "onboardingToMainShell",
            ) { onboarded ->
                if (!onboarded) {
                    OnboardingScreen(
                        state = uiState,
                        store = store,
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Swipeable 3-Tab HorizontalPager (DOJO, ZCITY, SETTINGS)
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            modifier = Modifier.fillMaxSize(),
                        ) { pageIndex ->
                            when (tabs[pageIndex]) {
                                AppTab.DOJO -> DojoTodayScreen(
                                    state = uiState,
                                    store = store,
                                    onNavigateToZCity = { navigateToTab(AppTab.ZCITY) },
                                    onOpenRestOathSheet = { activeInfoSheet = RootInfoSheet.RestOath },
                                    onOpenStreakSheet = { activeInfoSheet = RootInfoSheet.Streak },
                                )
                                AppTab.ZCITY -> ZCityJourneyScreen(
                                    state = uiState,
                                    store = store,
                                    onOpenStreakSheet = { activeInfoSheet = RootInfoSheet.Streak },
                                    onOpenDojoCalendarSheet = { activeInfoSheet = RootInfoSheet.DojoCalendar },
                                    onOpenDistrictDetailSheet = { level ->
                                        activeInfoSheet = RootInfoSheet.DistrictDetail(level)
                                    },
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    state = uiState,
                                    store = store,
                                    onRequestThemeChange = ::handleThemeChange,
                                )
                            }
                        }

                        // Floating Strictly Icon-Only Bottom Dock with Fluid Gliding Hero Gold Pill
                        val rawPagerPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                            .coerceIn(0f, tabs.lastIndex.toFloat())
                        OpmIconDock(
                            currentTab = uiState.currentTab,
                            pagerPosition = rawPagerPos,
                            onSelectTab = { navigateToTab(it) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 14.dp),
                        )

                        // Smooth Slide-Up + Subtle Scale/Fade Active Workout Overlay
                        AnimatedVisibility(
                            visible = uiState.isWorkoutScreenOpen,
                            enter = if (reduceMotion) {
                                fadeIn(tween(150))
                            } else {
                                slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 6 } +
                                    fadeIn(tween(260)) +
                                    scaleIn(tween(260, easing = FastOutSlowInEasing), initialScale = 0.96f)
                            },
                            exit = if (reduceMotion) {
                                fadeOut(tween(120))
                            } else {
                                slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { it / 6 } +
                                    fadeOut(tween(200)) +
                                    scaleOut(tween(200), targetScale = 0.97f)
                            },
                            label = "activeWorkoutOverlay",
                        ) {
                            ActiveWorkoutScreen(
                                state = uiState,
                                store = store,
                            )
                        }
                    }
                }
            }

            // Interactive Info Bottom Sheets (Rest Oath, Streak Flame, Dojo Calendar & Evolution, District Detail)
            OpmAnimatedBottomSheet(
                visible = activeInfoSheet != null,
                onDismiss = {
                    store.triggerLightTick()
                    activeInfoSheet = null
                },
            ) {
                when (val sheet = lastInfoSheet) {
                    RootInfoSheet.RestOath -> RestOathSheetContent(
                        state = uiState,
                        onDismiss = {
                            store.triggerLightTick()
                            activeInfoSheet = null
                        },
                    )
                    RootInfoSheet.Streak -> StreakDetailSheetContent(
                        state = uiState,
                        onDismiss = {
                            store.triggerLightTick()
                            activeInfoSheet = null
                        },
                    )
                    RootInfoSheet.DojoCalendar -> DojoCalendarSheetContent(
                        state = uiState,
                        onDismiss = {
                            store.triggerLightTick()
                            activeInfoSheet = null
                        },
                    )
                    is RootInfoSheet.DistrictDetail -> DistrictDetailSheetContent(
                        level = sheet.level,
                        currentLevel = uiState.currentLevelSpec.level,
                        useMiles = uiState.preferences.useMiles,
                        onSwitchLevel = {
                            store.setLevel(sheet.level.level)
                            activeInfoSheet = null
                        },
                        onDismiss = {
                            store.triggerLightTick()
                            activeInfoSheet = null
                        },
                    )
                }
            }

            // Full-screen Victory Celebration + 1-Tap Effort Check-In Overlay (Scrim Fade + Spring Slide-Up)
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(
                    visible = uiState.victoryModal != null,
                    enter = fadeIn(tween(if (reduceMotion) 100 else 220)),
                    exit = fadeOut(tween(if (reduceMotion) 100 else 180)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x880D1224)),
                    )
                }

                AnimatedVisibility(
                    visible = uiState.victoryModal != null,
                    enter = if (reduceMotion) {
                        fadeIn(tween(OpmMotion.SheetEnterMs))
                    } else {
                        slideInVertically(animationSpec = OpmMotion.SheetSpring) { it / 2 } +
                            fadeIn(tween(220))
                    },
                    exit = if (reduceMotion) {
                        fadeOut(tween(OpmMotion.SheetExitMs))
                    } else {
                        slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { it / 3 } +
                            fadeOut(tween(180))
                    },
                    label = "victorySheetOverlay",
                ) {
                    lastVictoryModal?.let { victory ->
                        VictorySheetOverlay(
                            victory = victory,
                            store = store,
                        )
                    }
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
