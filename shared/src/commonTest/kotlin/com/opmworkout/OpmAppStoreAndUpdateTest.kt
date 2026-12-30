package com.opmworkout

import com.opmworkout.data.GitHubUpdateChecker
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.WorkoutRepository
import com.opmworkout.domain.CalendarDate
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.EffortRating
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.RestDayUpdateResult
import com.opmworkout.domain.SemVer
import com.opmworkout.domain.UpdateCheckState
import com.opmworkout.platform.HapticEngine
import com.opmworkout.platform.HttpPlatformClient
import com.opmworkout.platform.HttpResponseData
import com.opmworkout.platform.InMemoryKeyValueStorage
import com.opmworkout.platform.MutableAppClock
import com.opmworkout.platform.NotificationScheduler
import com.opmworkout.platform.NoOpUrlOpener
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OpmAppStoreAndUpdateTest {

    private class RecordingHaptics : HapticEngine {
        val events = mutableListOf<String>()
        override fun lightTick() { events += "light" }
        override fun mediumTap() { events += "medium" }
        override fun heavyLock() { events += "lock" }
        override fun successCelebration() { events += "success" }
        override fun warningBuzz() { events += "warning" }
    }

    private class FakeNotifications(var granted: Boolean = true) : NotificationScheduler {
        var scheduledCount = 0
        var cancelledCount = 0
        var lastHour = -1
        var lastMinute = -1

        override fun hasPermission(): Boolean = granted
        override fun requestPermission(onResult: (Boolean) -> Unit) = onResult(granted)
        override fun scheduleDailyReminder(hour: Int, minute: Int) {
            scheduledCount++
            lastHour = hour
            lastMinute = minute
        }
        override fun cancelReminders() {
            cancelledCount++
        }
    }

    private class FakeHttpClient(
        var handler: (String) -> HttpResponseData,
    ) : HttpPlatformClient {
        override suspend fun get(url: String, headers: Map<String, String>): HttpResponseData = handler(url)
    }

    @Test
    fun fullOnboardingLockWorkoutCompletionAndPersistenceRoundTrip() {
        val storage = InMemoryKeyValueStorage()
        // 2026-12-28 = Monday (training day when Wed & Sun are rest days)
        val clock = MutableAppClock(epochDay = CalendarDate.dateToEpochDay(2026, 12, 28))
        val haptics = RecordingHaptics()
        val notifications = FakeNotifications(granted = true)
        val httpClient = FakeHttpClient { HttpResponseData(404, "{}") }
        val testScope = TestScope(UnconfinedTestDispatcher())

        val store = OpmAppStore(
            repository = WorkoutRepository(storage),
            clock = clock,
            haptics = haptics,
            notificationScheduler = notifications,
            urlOpener = NoOpUrlOpener,
            updateChecker = GitHubUpdateChecker(httpClient, clock),
            scope = testScope,
        )

        // Commit onboarding with default Wed & Sun locked rest days
        val commitResult = store.commitOnboardingAndLockRestDays(
            notificationsEnabled = true,
            reminderHour = 7,
            reminderMinute = 30,
        )
        assertIs<RestDayUpdateResult.Success>(commitResult)
        assertTrue(store.state.value.preferences.hasCompletedOnboarding)
        assertTrue(store.state.value.restDaySchedule.isLocked)
        assertEquals(1, notifications.scheduledCount)
        assertEquals(7, notifications.lastHour)
        assertEquals(30, notifications.lastMinute)
        assertTrue("lock" in haptics.events)

        // Attempt to change locked rest days MUST fail and keep Wed & Sun intact
        val blocked = store.attemptChangeLockedRestDays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        assertIs<RestDayUpdateResult.Locked>(blocked)
        assertEquals(setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY), store.state.value.restDaySchedule.restDays)

        // Start workout, log sets across pillars, verify rest timer & completion
        store.startOrResumeWorkout(PillarType.PUSH)
        assertTrue(store.state.value.isWorkoutScreenOpen)
        store.toggleSetChip(PillarType.PUSH, 0)
        assertEquals(1, store.state.value.activeSession?.completedSetsFor(PillarType.PUSH))
        assertTrue(store.state.value.activeSession?.isRestTimerRunning == true)
        store.tickRestTimer()
        assertEquals(44, store.state.value.activeSession?.restTimerRemainingSeconds)
        store.skipRestTimer()
        assertFalse(store.state.value.activeSession?.isRestTimerRunning == true)

        PillarType.ordered.forEach { pillar -> store.completePillar(pillar) }
        assertTrue(store.state.value.activeSession?.isAllComplete(store.state.value.currentLevelSpec) == true)

        store.finishWorkout()
        assertEquals(1, store.state.value.streak.currentStreak)
        assertNotNull(store.state.value.victoryModal)
        assertEquals(listOf("tatami_mat"), store.state.value.victoryModal?.newlyEarnedMilestones?.map { it.id })
        assertTrue("success" in haptics.events)

        // Post-workout Effort Check-in
        store.submitEffortRating(EffortRating.JUST_RIGHT)
        assertEquals(EffortRating.JUST_RIGHT, store.state.value.todayLog?.effortRating)

        // Disable notifications cleanly
        store.setNotificationsEnabled(false)
        assertFalse(store.state.value.preferences.notificationsEnabled)
        assertEquals(1, notifications.cancelledCount)

        // Reload brand-new store from the same KeyValueStorage -> state persists cleanly!
        val reloaded = OpmAppStore(
            repository = WorkoutRepository(storage),
            clock = clock,
            haptics = haptics,
            notificationScheduler = notifications,
            urlOpener = NoOpUrlOpener,
            updateChecker = GitHubUpdateChecker(httpClient, clock),
            scope = testScope,
        )
        assertTrue(reloaded.state.value.preferences.hasCompletedOnboarding)
        assertTrue(reloaded.state.value.restDaySchedule.isLocked)
        assertEquals(1, reloaded.state.value.streak.currentStreak)
        assertEquals(EffortRating.JUST_RIGHT, reloaded.state.value.todayLog?.effortRating)
        assertFalse(reloaded.state.value.preferences.notificationsEnabled)
    }

    @Test
    fun semVerAndGitHubUpdateCheckerHandleAllStates() = runTest {
        assertTrue(SemVer.isNewer("v1.2.0", "1.0.0"))
        assertTrue(SemVer.isNewer("1.0.1", "1.0.0"))
        assertTrue(SemVer.isNewer("1.0.0", "1.0.0-beta.1"))
        assertFalse(SemVer.isNewer("v1.0.0", "1.0.0"))
        assertFalse(SemVer.isNewer("0.9.9", "1.0.0"))

        val clock = MutableAppClock(epochDay = 20_500L)

        // 200 with newer release
        val newerChecker = GitHubUpdateChecker(
            httpClient = FakeHttpClient {
                HttpResponseData(
                    statusCode = 200,
                    body = """{"tag_name":"v1.3.0","name":"Z-City Spring Update","body":"Faster timers","html_url":"https://github.com/danielbolivar/opm-workout/releases/tag/v1.3.0"}""",
                )
            },
            clock = clock,
            currentVersion = "1.0.0",
        )
        val available = assertIs<UpdateCheckState.UpdateAvailable>(newerChecker.checkForUpdate())
        assertEquals("1.3.0", available.latestVersion)
        assertEquals("Z-City Spring Update", available.releaseTitle)

        // 200 with same version
        val upToDateChecker = GitHubUpdateChecker(
            httpClient = FakeHttpClient {
                HttpResponseData(statusCode = 200, body = """{"tag_name":"v1.0.0"}""")
            },
            clock = clock,
            currentVersion = "1.0.0",
        )
        assertIs<UpdateCheckState.UpToDate>(upToDateChecker.checkForUpdate())

        // 404 (no releases published yet)
        val noReleasesChecker = GitHubUpdateChecker(
            httpClient = FakeHttpClient { HttpResponseData(statusCode = 404, body = "{}") },
            clock = clock,
            currentVersion = "1.0.0",
        )
        assertIs<UpdateCheckState.NoReleasesYet>(noReleasesChecker.checkForUpdate())

        // Network failure
        val offlineChecker = GitHubUpdateChecker(
            httpClient = FakeHttpClient { throw RuntimeException("No internet") },
            clock = clock,
            currentVersion = "1.0.0",
        )
        assertIs<UpdateCheckState.Error>(offlineChecker.checkForUpdate())
    }
}
