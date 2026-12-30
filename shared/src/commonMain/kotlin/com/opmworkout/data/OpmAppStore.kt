package com.opmworkout.data

import com.opmworkout.domain.APP_VERSION
import com.opmworkout.domain.ActiveWorkoutSession
import com.opmworkout.domain.AppPreferences
import com.opmworkout.domain.CoPilotLevelAdvisor
import com.opmworkout.domain.CoPilotRecommendation
import com.opmworkout.domain.CompletedWorkoutLog
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.DojoMilestone
import com.opmworkout.domain.DojoMilestoneCatalog
import com.opmworkout.domain.EffortRating
import com.opmworkout.domain.GITHUB_RELEASES_PAGE_URL
import com.opmworkout.domain.MilestoneProgressStats
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.RestDaySchedule
import com.opmworkout.domain.RestDayUpdateResult
import com.opmworkout.domain.StreakEngine
import com.opmworkout.domain.StreakSummary
import com.opmworkout.domain.ThemeMode
import com.opmworkout.domain.UpdateCheckState
import com.opmworkout.domain.WorkoutCatalog
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.platform.AppClock
import com.opmworkout.platform.HapticEngine
import com.opmworkout.platform.HttpPlatformClient
import com.opmworkout.platform.NotificationScheduler
import com.opmworkout.platform.UrlOpener
import com.opmworkout.platform.createPlatformClock
import com.opmworkout.platform.createPlatformHapticEngine
import com.opmworkout.platform.createPlatformHttpClient
import com.opmworkout.platform.createPlatformKeyValueStorage
import com.opmworkout.platform.createPlatformNotificationScheduler
import com.opmworkout.platform.createPlatformUrlOpener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 3-tab icon-only floating bottom navigation destinations.
 */
enum class AppTab {
    DOJO,
    ZCITY,
    SETTINGS,
}

enum class HeroMascotState {
    IDLE_READY,
    TRAINING_PUMPED,
    ON_FIRE_STREAK,
    COZY_REST_DAY,
    VICTORY_CELEBRATION,
    GENTLE_NUDGE,
}

data class VictoryModalState(
    val level: Int,
    val newStreak: Int,
    val newlyEarnedMilestones: List<DojoMilestone>,
    val selectedEffort: EffortRating? = null,
    val coPilotAfterRating: CoPilotRecommendation? = null,
)

data class OpmUiState(
    val currentTab: AppTab = AppTab.DOJO,
    val preferences: AppPreferences = AppPreferences(),
    val restDaySchedule: RestDaySchedule = RestDaySchedule(),
    val draftRestDays: Set<DayOfWeek> = RestDaySchedule.DEFAULT_REST_DAYS,
    val draftStartLevel: Int = WorkoutCatalog.MIN_LEVEL,
    val currentLevelSpec: WorkoutLevel = WorkoutCatalog.level(WorkoutCatalog.MIN_LEVEL),
    val allLevels: List<WorkoutLevel> = WorkoutCatalog.levels,
    val streak: StreakSummary,
    val activeSession: ActiveWorkoutSession? = null,
    val isWorkoutScreenOpen: Boolean = false,
    val todayLog: CompletedWorkoutLog? = null,
    val mascotState: HeroMascotState = HeroMascotState.IDLE_READY,
    val coPilotRecommendation: CoPilotRecommendation? = null,
    val unlockedMilestones: List<DojoMilestone> = emptyList(),
    val allMilestones: List<DojoMilestone> = DojoMilestoneCatalog.milestones,
    val victoryModal: VictoryModalState? = null,
    val updateState: UpdateCheckState = UpdateCheckState.Idle,
    val appVersion: String = APP_VERSION,
    val notificationPermissionGranted: Boolean = true,
    val transientMessage: String? = null,
    val todayEpochDay: Long = 0L,
    val todayDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    val workoutLogs: Map<Long, CompletedWorkoutLog> = emptyMap(),
)

/**
 * Unidirectional StateFlow store owning all OPM Workout state, persistence,
 * Co-Pilot readiness, locked rest days, milestones, haptics, notifications, and update checks.
 */
class OpmAppStore(
    private val repository: WorkoutRepository,
    private val clock: AppClock,
    private val haptics: HapticEngine,
    private val notificationScheduler: NotificationScheduler,
    private val urlOpener: UrlOpener,
    private val updateChecker: GitHubUpdateChecker,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) {
    private var persisted: PersistedAppState = repository.load()
    private var currentTab: AppTab = AppTab.DOJO
    private var draftRestDays: Set<DayOfWeek> = persisted.restDaySchedule.restDays
    private var draftStartLevel: Int = persisted.preferences.currentLevel
    private var isWorkoutScreenOpen: Boolean = false
    private var victoryModal: VictoryModalState? = null
    private var updateState: UpdateCheckState = UpdateCheckState.Idle
    private var transientMessage: String? = null

    private val _state = MutableStateFlow(buildUiState())
    val state: StateFlow<OpmUiState> = _state.asStateFlow()

    init {
        reconcileMilestonesAndPublish(saveIfChanged = true)
    }

    // region Navigation & Lifecycle

    fun selectTab(tab: AppTab) {
        if (currentTab == tab) return
        currentTab = tab
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun refreshDay() {
        val today = clock.todayEpochDay()
        val active = persisted.activeSession
        if (active != null && active.epochDay != today) {
            persisted = persisted.copy(activeSession = null)
            isWorkoutScreenOpen = false
            repository.save(persisted)
        }
        reconcileMilestonesAndPublish(saveIfChanged = true)
    }

    fun dismissTransientMessage() {
        if (transientMessage != null) {
            transientMessage = null
            publish()
        }
    }

    // endregion

    // region Direct Haptic Helpers for Tactile UI Gestures

    fun triggerLightTick() = ifHaptics { haptics.lightTick() }
    fun triggerMediumTap() = ifHaptics { haptics.mediumTap() }
    fun triggerHeavyLock() = ifHaptics { haptics.heavyLock() }
    fun triggerWarningBuzz() = ifHaptics { haptics.warningBuzz() }

    // endregion

    // region Onboarding & Permanent Rest-Day Commitment Lock

    fun setDraftStartLevel(level: Int) {
        val clamped = level.coerceIn(WorkoutCatalog.MIN_LEVEL, WorkoutCatalog.MAX_LEVEL)
        if (draftStartLevel == clamped) return
        draftStartLevel = clamped
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun toggleDraftRestDay(day: DayOfWeek) {
        if (persisted.restDaySchedule.isLocked) {
            transientMessage = "Your 2 rest days are permanently locked."
            ifHaptics { haptics.warningBuzz() }
            publish()
            return
        }
        val next = draftRestDays.toMutableList()
        if (day in next) {
            next.remove(day)
        } else {
            if (next.size >= RestDaySchedule.REQUIRED_REST_DAYS_COUNT) {
                next.removeAt(0)
            }
            next.add(day)
        }
        draftRestDays = next.toSet()
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun commitOnboardingAndLockRestDays(
        notificationsEnabled: Boolean,
        reminderHour: Int = persisted.preferences.reminderHour,
        reminderMinute: Int = persisted.preferences.reminderMinute,
    ): RestDayUpdateResult {
        val updatedScheduleResult = persisted.restDaySchedule.updateRestDays(draftRestDays)
        val updatedSchedule = when (updatedScheduleResult) {
            is RestDayUpdateResult.Success -> updatedScheduleResult.schedule
            else -> {
                ifHaptics { haptics.warningBuzz() }
                transientMessage = when (updatedScheduleResult) {
                    is RestDayUpdateResult.InvalidSelection -> updatedScheduleResult.message
                    is RestDayUpdateResult.Locked -> updatedScheduleResult.message
                    is RestDayUpdateResult.Success -> null
                }
                publish()
                return updatedScheduleResult
            }
        }

        val today = clock.todayEpochDay()
        val commitResult = updatedSchedule.commitAndLock(today)
        if (commitResult !is RestDayUpdateResult.Success) {
            ifHaptics { haptics.warningBuzz() }
            publish()
            return commitResult
        }

        val clampedHour = reminderHour.coerceIn(0, 23)
        val clampedMinute = reminderMinute.coerceIn(0, 59)
        val startLevel = draftStartLevel.coerceIn(WorkoutCatalog.MIN_LEVEL, WorkoutCatalog.MAX_LEVEL)

        persisted = persisted.copy(
            restDaySchedule = commitResult.schedule,
            preferences = persisted.preferences.copy(
                currentLevel = startLevel,
                highestLevelReached = maxOf(persisted.preferences.highestLevelReached, startLevel),
                hasCompletedOnboarding = true,
                notificationsEnabled = notificationsEnabled,
                reminderHour = clampedHour,
                reminderMinute = clampedMinute,
                levelEnteredAtEpochDay = today,
                coPilotSnoozeUntilSessionCount = 0,
            ),
        )
        repository.save(persisted)
        ifHaptics { haptics.heavyLock() }

        if (notificationsEnabled) {
            if (notificationScheduler.hasPermission()) {
                notificationScheduler.scheduleDailyReminder(clampedHour, clampedMinute)
            } else {
                notificationScheduler.requestPermission { granted ->
                    if (granted) {
                        notificationScheduler.scheduleDailyReminder(clampedHour, clampedMinute)
                    } else {
                        persisted = persisted.copy(
                            preferences = persisted.preferences.copy(notificationsEnabled = false),
                        )
                        repository.save(persisted)
                    }
                    publish()
                }
            }
        } else {
            notificationScheduler.cancelReminders()
        }

        reconcileMilestonesAndPublish(saveIfChanged = true)
        return commitResult
    }

    fun attemptChangeLockedRestDays(newDays: Set<DayOfWeek>): RestDayUpdateResult {
        val result = persisted.restDaySchedule.updateRestDays(newDays)
        when (result) {
            is RestDayUpdateResult.Success -> {
                persisted = persisted.copy(restDaySchedule = result.schedule)
                draftRestDays = result.schedule.restDays
                repository.save(persisted)
                publish()
            }
            is RestDayUpdateResult.Locked -> {
                transientMessage = result.message
                ifHaptics { haptics.warningBuzz() }
                publish()
            }
            is RestDayUpdateResult.InvalidSelection -> {
                transientMessage = result.message
                ifHaptics { haptics.warningBuzz() }
                publish()
            }
        }
        return result
    }

    // endregion

    // region Active Workout & Set Tracking

    fun startOrResumeWorkout(initialPillar: PillarType = PillarType.PUSH) {
        val today = clock.todayEpochDay()
        val prefs = persisted.preferences
        val existing = persisted.activeSession?.takeIf {
            it.epochDay == today && it.level == prefs.currentLevel
        }
        val session = existing?.copy(selectedPillar = initialPillar) ?: ActiveWorkoutSession(
            epochDay = today,
            level = prefs.currentLevel,
            selectedPillar = initialPillar,
            sessionUseNoEquipmentPull = prefs.useNoEquipmentPull,
            sessionUseClassicSitUps = !prefs.useSpineSafeCore,
            sessionUseIndoorCardio = prefs.useIndoorCardio,
            startedAtMillis = clock.currentTimeMillis(),
        )
        persisted = persisted.copy(activeSession = session)
        isWorkoutScreenOpen = true
        repository.save(persisted)
        ifHaptics { haptics.mediumTap() }
        publish()
    }

    fun closeActiveSession() {
        isWorkoutScreenOpen = false
        publish()
    }

    fun discardActiveSession() {
        persisted = persisted.copy(activeSession = null)
        isWorkoutScreenOpen = false
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun selectPillar(pillar: PillarType) {
        val session = ensureTodaySession(pillar)
        persisted = persisted.copy(activeSession = session.copy(selectedPillar = pillar))
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun toggleSetChip(pillar: PillarType, setIndex: Int) {
        val session = ensureTodaySession(pillar)
        val levelSpec = WorkoutCatalog.level(session.level)
        val beforeCount = session.completedSetsFor(pillar)
        var updated = session.toggleSet(pillar, setIndex, levelSpec).copy(selectedPillar = pillar)
        val afterCount = updated.completedSetsFor(pillar)

        if (afterCount > beforeCount) {
            val restSecs = levelSpec.exerciseFor(pillar).setPrescription.restSeconds
            val pillarJustCompleted = updated.isPillarComplete(pillar, levelSpec)
            if (restSecs > 0 && !pillarJustCompleted) {
                updated = updated.copy(
                    restTimerRemainingSeconds = restSecs,
                    restTimerTotalSeconds = restSecs,
                    isRestTimerRunning = true,
                )
            }
            ifHaptics {
                if (pillarJustCompleted) haptics.mediumTap() else haptics.lightTick()
            }
        } else {
            ifHaptics { haptics.lightTick() }
        }

        persisted = persisted.copy(activeSession = updated)
        repository.save(persisted)
        publish()
    }

    fun completeNextSet(pillar: PillarType) {
        val session = ensureTodaySession(pillar)
        val levelSpec = WorkoutCatalog.level(session.level)
        val current = session.completedSetsFor(pillar)
        val total = session.totalSetsFor(pillar, levelSpec)
        if (current >= total) return
        toggleSetChip(pillar, current)
    }

    fun completePillar(pillar: PillarType) {
        val session = ensureTodaySession(pillar)
        val levelSpec = WorkoutCatalog.level(session.level)
        val updated = session.completePillar(pillar, levelSpec).copy(
            selectedPillar = pillar,
            isRestTimerRunning = false,
            restTimerRemainingSeconds = 0,
        )
        persisted = persisted.copy(activeSession = updated)
        repository.save(persisted)
        ifHaptics { haptics.mediumTap() }
        publish()
    }

    fun toggleSessionPullSwap() {
        val session = ensureTodaySession()
        persisted = persisted.copy(
            activeSession = session.copy(sessionUseNoEquipmentPull = !session.sessionUseNoEquipmentPull),
        )
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun toggleSessionCoreSwap() {
        val session = ensureTodaySession()
        val enablingClassic = !session.sessionUseClassicSitUps
        if (enablingClassic && !persisted.preferences.seenClassicSitUpsTip) {
            transientMessage =
                "Spine-safety tip: keep your chin neutral, avoid anchoring feet hard, and stop if your lower back pinches."
            persisted = persisted.copy(
                preferences = persisted.preferences.copy(seenClassicSitUpsTip = true),
            )
        }
        persisted = persisted.copy(
            activeSession = session.copy(sessionUseClassicSitUps = enablingClassic),
        )
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun toggleSessionCardioSwap() {
        val session = ensureTodaySession()
        persisted = persisted.copy(
            activeSession = session.copy(sessionUseIndoorCardio = !session.sessionUseIndoorCardio),
        )
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun startRestTimer(seconds: Int = 60) {
        val session = ensureTodaySession()
        val clamped = seconds.coerceIn(5, 600)
        persisted = persisted.copy(
            activeSession = session.copy(
                restTimerRemainingSeconds = clamped,
                restTimerTotalSeconds = clamped,
                isRestTimerRunning = true,
            ),
        )
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun tickRestTimer() {
        val session = persisted.activeSession ?: return
        if (!session.isRestTimerRunning) return
        val nextRemaining = (session.restTimerRemainingSeconds - 1).coerceAtLeast(0)
        val stillRunning = nextRemaining > 0
        persisted = persisted.copy(
            activeSession = session.copy(
                restTimerRemainingSeconds = nextRemaining,
                isRestTimerRunning = stillRunning,
            ),
        )
        if (!stillRunning) {
            ifHaptics { haptics.mediumTap() }
        }
        publish()
    }

    fun addRestSeconds(delta: Int = 15) {
        val session = persisted.activeSession ?: return
        val updatedRemaining = (session.restTimerRemainingSeconds + delta).coerceIn(0, 600)
        val updatedTotal = maxOf(session.restTimerTotalSeconds, updatedRemaining).coerceAtLeast(1)
        persisted = persisted.copy(
            activeSession = session.copy(
                restTimerRemainingSeconds = updatedRemaining,
                restTimerTotalSeconds = updatedTotal,
                isRestTimerRunning = updatedRemaining > 0,
            ),
        )
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun skipRestTimer() {
        val session = persisted.activeSession ?: return
        persisted = persisted.copy(
            activeSession = session.copy(
                restTimerRemainingSeconds = 0,
                isRestTimerRunning = false,
            ),
        )
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun finishWorkout() {
        val today = clock.todayEpochDay()
        val session = persisted.activeSession ?: ensureTodaySession()
        val levelSpec = WorkoutCatalog.level(session.level)

        val elapsedMinutes = if (session.startedAtMillis > 0L) {
            ((clock.currentTimeMillis() - session.startedAtMillis) / 60_000L).toInt().coerceAtLeast(1)
        } else {
            20
        }

        val existingLogs = persisted.workoutLogs.toMutableMap()
        val existingToday = existingLogs[today]
        val completedLog = CompletedWorkoutLog(
            epochDay = today,
            level = session.level,
            completedPillars = PillarType.ordered.toSet(),
            effortRating = existingToday?.effortRating,
            isRestDayBonus = false,
            restRecoveryCheckedIds = existingToday?.restRecoveryCheckedIds ?: emptySet(),
            earnedMilestoneIds = existingToday?.earnedMilestoneIds ?: emptyList(),
            durationMinutes = elapsedMinutes,
        )
        existingLogs[today] = completedLog

        val newStreak = StreakEngine.compute(
            todayEpochDay = today,
            restSchedule = persisted.restDaySchedule,
            logsByEpochDay = existingLogs,
        )
        val highestLevel = maxOf(persisted.preferences.highestLevelReached, levelSpec.level)
        val stats = MilestoneProgressStats(
            totalWorkoutsCompleted = newStreak.totalWorkoutsCompleted,
            currentStreak = newStreak.currentStreak,
            longestStreak = newStreak.longestStreak,
            highestLevelReached = highestLevel,
            totalRestDaysProtected = newStreak.totalRestDaysProtected,
        )
        val newlyEarned = DojoMilestoneCatalog.newlyUnlocked(persisted.unlockedMilestoneIds, stats)
        val updatedUnlockedIds = DojoMilestoneCatalog.evaluateUnlockedIds(persisted.unlockedMilestoneIds, stats)

        existingLogs[today] = completedLog.copy(
            earnedMilestoneIds = (completedLog.earnedMilestoneIds + newlyEarned.map { it.id }).distinct(),
        )

        persisted = persisted.copy(
            preferences = persisted.preferences.copy(highestLevelReached = highestLevel),
            workoutLogs = existingLogs,
            unlockedMilestoneIds = updatedUnlockedIds,
            activeSession = null,
        )
        isWorkoutScreenOpen = false
        repository.save(persisted)

        val initialCoPilot = CoPilotLevelAdvisor.evaluate(
            currentLevel = persisted.preferences.currentLevel,
            levelEnteredAtEpochDay = persisted.preferences.levelEnteredAtEpochDay,
            coPilotSnoozeUntilSessionCount = persisted.preferences.coPilotSnoozeUntilSessionCount,
            logsByEpochDay = persisted.workoutLogs,
        )

        victoryModal = VictoryModalState(
            level = session.level,
            newStreak = newStreak.currentStreak,
            newlyEarnedMilestones = newlyEarned,
            selectedEffort = existingLogs[today]?.effortRating,
            coPilotAfterRating = initialCoPilot,
        )
        ifHaptics { haptics.successCelebration() }
        publish()
    }

    // endregion

    // region Victory Effort Check-in & Co-Pilot Level-Up

    fun submitEffortRating(rating: EffortRating) {
        val today = clock.todayEpochDay()
        val existingLog = persisted.workoutLogs[today] ?: return
        val updatedLogs = persisted.workoutLogs.toMutableMap().apply {
            this[today] = existingLog.copy(effortRating = rating)
        }
        persisted = persisted.copy(workoutLogs = updatedLogs)
        repository.save(persisted)

        val recommendation = CoPilotLevelAdvisor.evaluate(
            currentLevel = persisted.preferences.currentLevel,
            levelEnteredAtEpochDay = persisted.preferences.levelEnteredAtEpochDay,
            coPilotSnoozeUntilSessionCount = persisted.preferences.coPilotSnoozeUntilSessionCount,
            logsByEpochDay = persisted.workoutLogs,
        )

        victoryModal = victoryModal?.copy(
            selectedEffort = rating,
            coPilotAfterRating = recommendation,
        )
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun dismissVictoryModal() {
        victoryModal = null
        publish()
    }

    fun acceptCoPilotLevelChange() {
        val recommendation = state.value.coPilotRecommendation
            ?: victoryModal?.coPilotAfterRating
            ?: return
        setLevel(recommendation.suggestedLevel)
        victoryModal = null
        transientMessage = "Moved to Level ${recommendation.suggestedLevel} · ${
            WorkoutCatalog.level(recommendation.suggestedLevel).district.name
        }!"
        publish()
    }

    fun snoozeCoPilotRecommendation() {
        val recommendation = state.value.coPilotRecommendation
            ?: victoryModal?.coPilotAfterRating
            ?: return
        val snoozeUntil = recommendation.sessionsAtCurrentLevel + CoPilotLevelAdvisor.SNOOZE_SESSION_DELTA
        persisted = persisted.copy(
            preferences = persisted.preferences.copy(coPilotSnoozeUntilSessionCount = snoozeUntil),
        )
        victoryModal = victoryModal?.copy(coPilotAfterRating = null)
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    // endregion

    // region Cozy Rest Day Active Recovery

    fun toggleRestRecoveryItem(itemId: String) {
        val today = clock.todayEpochDay()
        val existing = persisted.workoutLogs[today]
        val updatedChecked = (existing?.restRecoveryCheckedIds ?: emptySet()).toMutableSet()
        if (itemId in updatedChecked) {
            updatedChecked.remove(itemId)
        } else {
            updatedChecked.add(itemId)
        }
        val updatedLog = existing?.copy(restRecoveryCheckedIds = updatedChecked) ?: CompletedWorkoutLog(
            epochDay = today,
            level = persisted.preferences.currentLevel,
            completedPillars = emptySet(),
            isRestDayBonus = true,
            restRecoveryCheckedIds = updatedChecked,
        )
        val updatedLogs = persisted.workoutLogs.toMutableMap().apply {
            this[today] = updatedLog
        }
        persisted = persisted.copy(workoutLogs = updatedLogs)
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    // endregion

    // region Level Switching & Settings

    fun setLevel(level: Int) {
        val clamped = level.coerceIn(WorkoutCatalog.MIN_LEVEL, WorkoutCatalog.MAX_LEVEL)
        if (persisted.preferences.currentLevel == clamped) return
        val today = clock.todayEpochDay()
        val newHighest = maxOf(persisted.preferences.highestLevelReached, clamped)
        persisted = persisted.copy(
            preferences = persisted.preferences.copy(
                currentLevel = clamped,
                highestLevelReached = newHighest,
                levelEnteredAtEpochDay = today,
                coPilotSnoozeUntilSessionCount = 0,
            ),
            activeSession = persisted.activeSession?.takeIf { it.level == clamped },
        )
        repository.save(persisted)
        ifHaptics { haptics.mediumTap() }
        reconcileMilestonesAndPublish(saveIfChanged = true)
    }

    fun setUseSpineSafeCore(enabled: Boolean) {
        var seenTip = persisted.preferences.seenClassicSitUpsTip
        if (!enabled && !seenTip) {
            transientMessage =
                "Classic Sit-ups enabled. Tip: keep chin neutral and stop if your lower back pinches."
            seenTip = true
        }
        updatePreferences {
            copy(
                useSpineSafeCore = enabled,
                seenClassicSitUpsTip = seenTip,
            )
        }
    }

    fun setUseNoEquipmentPull(enabled: Boolean) {
        updatePreferences { copy(useNoEquipmentPull = enabled) }
    }

    fun setUseIndoorCardio(enabled: Boolean) {
        updatePreferences { copy(useIndoorCardio = enabled) }
    }

    fun setUseMiles(enabled: Boolean) {
        updatePreferences { copy(useMiles = enabled) }
    }

    fun setThemeMode(mode: ThemeMode) {
        updatePreferences { copy(themeMode = mode) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        persisted = persisted.copy(
            preferences = persisted.preferences.copy(hapticsEnabled = enabled),
        )
        repository.save(persisted)
        if (enabled) haptics.lightTick()
        publish()
    }

    fun setReduceMotion(enabled: Boolean) {
        updatePreferences { copy(reduceMotion = enabled) }
    }

    fun markClassicSitUpsTipSeen() {
        updatePreferences { copy(seenClassicSitUpsTip = true) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        if (!enabled) {
            notificationScheduler.cancelReminders()
            persisted = persisted.copy(
                preferences = persisted.preferences.copy(notificationsEnabled = false),
            )
            repository.save(persisted)
            ifHaptics { haptics.lightTick() }
            publish()
            return
        }

        val hour = persisted.preferences.reminderHour
        val minute = persisted.preferences.reminderMinute
        if (notificationScheduler.hasPermission()) {
            notificationScheduler.scheduleDailyReminder(hour, minute)
            persisted = persisted.copy(
                preferences = persisted.preferences.copy(notificationsEnabled = true),
            )
            repository.save(persisted)
            ifHaptics { haptics.lightTick() }
            publish()
        } else {
            notificationScheduler.requestPermission { granted ->
                if (granted) {
                    notificationScheduler.scheduleDailyReminder(hour, minute)
                } else {
                    transientMessage = "Notification permission denied. Enable it in system settings anytime."
                }
                persisted = persisted.copy(
                    preferences = persisted.preferences.copy(notificationsEnabled = granted),
                )
                repository.save(persisted)
                publish()
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        val clampedHour = hour.coerceIn(0, 23)
        val clampedMinute = minute.coerceIn(0, 59)
        persisted = persisted.copy(
            preferences = persisted.preferences.copy(
                reminderHour = clampedHour,
                reminderMinute = clampedMinute,
            ),
        )
        repository.save(persisted)
        if (persisted.preferences.notificationsEnabled && notificationScheduler.hasPermission()) {
            notificationScheduler.scheduleDailyReminder(clampedHour, clampedMinute)
        }
        ifHaptics { haptics.lightTick() }
        publish()
    }

    fun checkForUpdates() {
        if (updateState is UpdateCheckState.Checking) return
        updateState = UpdateCheckState.Checking
        ifHaptics { haptics.lightTick() }
        publish()
        scope.launch {
            updateState = updateChecker.checkForUpdate()
            publish()
        }
    }

    fun openUpdateReleasePage() {
        val url = (updateState as? UpdateCheckState.UpdateAvailable)?.htmlUrl
            ?: GITHUB_RELEASES_PAGE_URL
        urlOpener.openUrl(url)
    }

    fun openGitHubReleasesPage() {
        urlOpener.openUrl(GITHUB_RELEASES_PAGE_URL)
    }

    /**
     * Full journey/profile reset — the ONLY way to clear locked rest days and start fresh.
     */
    fun resetAllProgress() {
        notificationScheduler.cancelReminders()
        repository.clear()
        persisted = PersistedAppState()
        draftRestDays = RestDaySchedule.DEFAULT_REST_DAYS
        draftStartLevel = WorkoutCatalog.MIN_LEVEL
        currentTab = AppTab.DOJO
        isWorkoutScreenOpen = false
        victoryModal = null
        updateState = UpdateCheckState.Idle
        transientMessage = "Journey reset. Ready for a fresh hero start!"
        ifHaptics { haptics.warningBuzz() }
        publish()
    }

    // endregion

    private fun updatePreferences(transform: AppPreferences.() -> AppPreferences) {
        persisted = persisted.copy(preferences = persisted.preferences.transform())
        repository.save(persisted)
        ifHaptics { haptics.lightTick() }
        publish()
    }

    private fun ensureTodaySession(selectedPillar: PillarType? = null): ActiveWorkoutSession {
        val today = clock.todayEpochDay()
        val prefs = persisted.preferences
        val existing = persisted.activeSession?.takeIf {
            it.epochDay == today && it.level == prefs.currentLevel
        }
        return existing ?: ActiveWorkoutSession(
            epochDay = today,
            level = prefs.currentLevel,
            selectedPillar = selectedPillar ?: PillarType.PUSH,
            sessionUseNoEquipmentPull = prefs.useNoEquipmentPull,
            sessionUseClassicSitUps = !prefs.useSpineSafeCore,
            sessionUseIndoorCardio = prefs.useIndoorCardio,
            startedAtMillis = clock.currentTimeMillis(),
        )
    }

    private fun reconcileMilestonesAndPublish(saveIfChanged: Boolean) {
        val today = clock.todayEpochDay()
        val streak = StreakEngine.compute(
            todayEpochDay = today,
            restSchedule = persisted.restDaySchedule,
            logsByEpochDay = persisted.workoutLogs,
        )
        val stats = MilestoneProgressStats(
            totalWorkoutsCompleted = streak.totalWorkoutsCompleted,
            currentStreak = streak.currentStreak,
            longestStreak = streak.longestStreak,
            highestLevelReached = maxOf(
                persisted.preferences.highestLevelReached,
                persisted.preferences.currentLevel,
            ),
            totalRestDaysProtected = streak.totalRestDaysProtected,
        )
        val evaluated = DojoMilestoneCatalog.evaluateUnlockedIds(persisted.unlockedMilestoneIds, stats)
        if (evaluated != persisted.unlockedMilestoneIds) {
            persisted = persisted.copy(unlockedMilestoneIds = evaluated)
            if (saveIfChanged) {
                repository.save(persisted)
            }
        }
        publish()
    }

    private fun publish() {
        _state.value = buildUiState()
    }

    private fun buildUiState(): OpmUiState {
        val today = clock.todayEpochDay()
        val todayDow = DayOfWeek.fromEpochDay(today)
        val prefs = persisted.preferences
        val levelSpec = WorkoutCatalog.level(prefs.currentLevel)
        val streak = StreakEngine.compute(
            todayEpochDay = today,
            restSchedule = persisted.restDaySchedule,
            logsByEpochDay = persisted.workoutLogs,
        )
        val todayLog = persisted.workoutLogs[today]
        val activeSession = persisted.activeSession?.takeIf { it.epochDay == today }
        val coPilot = CoPilotLevelAdvisor.evaluate(
            currentLevel = prefs.currentLevel,
            levelEnteredAtEpochDay = prefs.levelEnteredAtEpochDay,
            coPilotSnoozeUntilSessionCount = prefs.coPilotSnoozeUntilSessionCount,
            logsByEpochDay = persisted.workoutLogs,
        )
        val mascotState = when {
            victoryModal != null -> HeroMascotState.VICTORY_CELEBRATION
            isWorkoutScreenOpen && activeSession != null -> HeroMascotState.TRAINING_PUMPED
            streak.isTodayRestDay -> HeroMascotState.COZY_REST_DAY
            todayLog?.isFullTrainingCompletion == true -> HeroMascotState.VICTORY_CELEBRATION
            streak.isStreakAtRisk -> HeroMascotState.GENTLE_NUDGE
            streak.currentStreak >= 3 -> HeroMascotState.ON_FIRE_STREAK
            else -> HeroMascotState.IDLE_READY
        }
        val unlockedMilestones = persisted.unlockedMilestoneIds.mapNotNull { DojoMilestoneCatalog.byId(it) }

        return OpmUiState(
            currentTab = currentTab,
            preferences = prefs,
            restDaySchedule = persisted.restDaySchedule,
            draftRestDays = draftRestDays,
            draftStartLevel = draftStartLevel,
            currentLevelSpec = levelSpec,
            allLevels = WorkoutCatalog.levels,
            streak = streak,
            activeSession = activeSession,
            isWorkoutScreenOpen = isWorkoutScreenOpen,
            todayLog = todayLog,
            mascotState = mascotState,
            coPilotRecommendation = coPilot,
            unlockedMilestones = unlockedMilestones,
            allMilestones = DojoMilestoneCatalog.milestones,
            victoryModal = victoryModal,
            updateState = updateState,
            appVersion = APP_VERSION,
            notificationPermissionGranted = notificationScheduler.hasPermission(),
            transientMessage = transientMessage,
            todayEpochDay = today,
            todayDayOfWeek = todayDow,
            workoutLogs = persisted.workoutLogs,
        )
    }

    private inline fun ifHaptics(block: () -> Unit) {
        if (persisted.preferences.hapticsEnabled) {
            block()
        }
    }

    companion object {
        fun createDefault(
            scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
        ): OpmAppStore {
            val storage = createPlatformKeyValueStorage()
            val clock = createPlatformClock()
            val httpClient: HttpPlatformClient = createPlatformHttpClient()
            return OpmAppStore(
                repository = WorkoutRepository(storage),
                clock = clock,
                haptics = createPlatformHapticEngine(),
                notificationScheduler = createPlatformNotificationScheduler(),
                urlOpener = createPlatformUrlOpener(),
                updateChecker = GitHubUpdateChecker(httpClient = httpClient, clock = clock),
                scope = scope,
            )
        }
    }
}
