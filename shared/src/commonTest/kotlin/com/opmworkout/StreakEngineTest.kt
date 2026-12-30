package com.opmworkout

import com.opmworkout.domain.CalendarDate
import com.opmworkout.domain.CompletedWorkoutLog
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.DayStatus
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.RestDaySchedule
import com.opmworkout.domain.StreakEngine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StreakEngineTest {

    // 2026-12-28 is a Monday
    private val monday = CalendarDate.dateToEpochDay(2026, 12, 28)
    private val tuesday = monday + 1
    private val wednesday = monday + 2 // Rest day (default)
    private val thursday = monday + 3
    private val friday = monday + 4
    private val saturday = monday + 5
    private val sunday = monday + 6 // Rest day (default)

    private val lockedWedSun = RestDaySchedule(
        restDays = setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY),
        isLocked = true,
        committedAtEpochDay = monday,
    )

    private fun fullLog(epochDay: Long, level: Int = 1) = CompletedWorkoutLog(
        epochDay = epochDay,
        level = level,
        completedPillars = PillarType.ordered.toSet(),
    )

    @Test
    fun lockedRestDayProtectsAndBridgesActiveStreak() {
        val logs = mapOf(
            monday to fullLog(monday),
            tuesday to fullLog(tuesday),
            // Wednesday is a locked rest day with NO workout log
            thursday to fullLog(thursday),
        )

        val summary = StreakEngine.compute(
            todayEpochDay = thursday,
            restSchedule = lockedWedSun,
            logsByEpochDay = logs,
        )

        assertEquals(4, summary.currentStreak)
        assertEquals(4, summary.longestStreak)
        assertEquals(3, summary.totalWorkoutsCompleted)
        assertEquals(1, summary.totalRestDaysProtected)
        assertFalse(summary.isStreakAtRisk)
        assertTrue(summary.isTodayCompleted)

        val stripByDay = summary.weeklyStrip.associateBy { it.dayOfWeek }
        assertEquals(DayStatus.COMPLETED, stripByDay[DayOfWeek.MONDAY]?.status)
        assertEquals(DayStatus.COMPLETED, stripByDay[DayOfWeek.TUESDAY]?.status)
        assertEquals(DayStatus.REST_PROTECTED, stripByDay[DayOfWeek.WEDNESDAY]?.status)
        assertEquals(DayStatus.COMPLETED, stripByDay[DayOfWeek.THURSDAY]?.status)
        assertEquals(DayStatus.UPCOMING, stripByDay[DayOfWeek.FRIDAY]?.status)
    }

    @Test
    fun pendingTodayPreservesActiveStreakAndFlagsAtRisk() {
        val logs = mapOf(
            monday to fullLog(monday),
            tuesday to fullLog(tuesday),
            // Wednesday = rest protected -> 3-day active streak entering Thursday
        )

        val summary = StreakEngine.compute(
            todayEpochDay = thursday,
            restSchedule = lockedWedSun,
            logsByEpochDay = logs,
        )

        assertEquals(3, summary.currentStreak)
        assertTrue(summary.isStreakAtRisk)
        assertFalse(summary.isTodayCompleted)
        assertEquals(DayStatus.TODAY_PENDING, summary.weeklyStrip[3].status)
    }

    @Test
    fun missedTrainingDayResetsCurrentStreakWhileKeepingLongestStreak() {
        val logs = mapOf(
            monday to fullLog(monday),
            tuesday to fullLog(tuesday),
            // Wednesday rest protected (streak=3)
            // Thursday MISSED!
            // Friday today pending
        )

        val summary = StreakEngine.compute(
            todayEpochDay = friday,
            restSchedule = lockedWedSun,
            logsByEpochDay = logs,
        )

        assertEquals(0, summary.currentStreak)
        assertEquals(3, summary.longestStreak)
        assertFalse(summary.isStreakAtRisk)
        assertEquals(DayStatus.MISSED, summary.weeklyStrip[3].status)
        assertEquals(DayStatus.TODAY_PENDING, summary.weeklyStrip[4].status)
    }

    @Test
    fun restDayWithOptionalRecoveryMarksBonusCompleted() {
        val logs = mapOf(
            monday to fullLog(monday),
            tuesday to fullLog(tuesday),
            wednesday to CompletedWorkoutLog(
                epochDay = wednesday,
                level = 1,
                isRestDayBonus = true,
                restRecoveryCheckedIds = setOf("easy_walk"),
            ),
        )

        val summary = StreakEngine.compute(
            todayEpochDay = wednesday,
            restSchedule = lockedWedSun,
            logsByEpochDay = logs,
        )

        assertTrue(summary.isTodayRestDay)
        assertTrue(summary.isTodayCompleted)
        assertEquals(3, summary.currentStreak)
        assertEquals(DayStatus.REST_BONUS_COMPLETED, summary.weeklyStrip[2].status)
    }

    @Test
    fun restDayBeforeAnyFirstWorkoutDoesNotFabricateStreak() {
        val summary = StreakEngine.compute(
            todayEpochDay = sunday,
            restSchedule = lockedWedSun,
            logsByEpochDay = emptyMap(),
        )
        assertEquals(0, summary.currentStreak)
        assertTrue(summary.isTodayRestDay)
        assertFalse(summary.isStreakAtRisk)
    }

    @Test
    fun upcomingRestDaysShowProtectedAndPreInstallDaysAreNotMarkedMissed() {
        // Fresh user installs and locks Wed & Sun on Tuesday
        val freshTuesdaySchedule = RestDaySchedule(
            restDays = setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY),
            isLocked = true,
            committedAtEpochDay = tuesday,
        )

        val summary = StreakEngine.compute(
            todayEpochDay = tuesday,
            restSchedule = freshTuesdaySchedule,
            logsByEpochDay = emptyMap(),
        )

        val stripByDay = summary.weeklyStrip.associateBy { it.dayOfWeek }
        // Monday is before journey start -> neutral UPCOMING, NOT red MISSED
        assertEquals(DayStatus.UPCOMING, stripByDay[DayOfWeek.MONDAY]?.status)
        assertEquals(DayStatus.TODAY_PENDING, stripByDay[DayOfWeek.TUESDAY]?.status)
        // Upcoming locked rest days (Wed & Sun) are clearly visible as REST_PROTECTED
        assertEquals(DayStatus.REST_PROTECTED, stripByDay[DayOfWeek.WEDNESDAY]?.status)
        assertEquals(DayStatus.UPCOMING, stripByDay[DayOfWeek.THURSDAY]?.status)
        assertEquals(DayStatus.UPCOMING, stripByDay[DayOfWeek.FRIDAY]?.status)
        assertEquals(DayStatus.UPCOMING, stripByDay[DayOfWeek.SATURDAY]?.status)
        assertEquals(DayStatus.REST_PROTECTED, stripByDay[DayOfWeek.SUNDAY]?.status)

        // Pre-install days in 28-day history grid must not show MISSED
        val preInstallEntries = summary.recentMonthGrid.filter { it.epochDay < tuesday }
        assertTrue(preInstallEntries.isNotEmpty())
        assertTrue(preInstallEntries.all { it.status == DayStatus.UPCOMING })
    }
}
