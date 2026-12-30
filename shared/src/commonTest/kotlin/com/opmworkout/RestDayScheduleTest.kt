package com.opmworkout

import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.RestDaySchedule
import com.opmworkout.domain.RestDayUpdateResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class RestDayScheduleTest {

    @Test
    fun defaultRestDaysAreWednesdayAndSundayUnlocked() {
        val schedule = RestDaySchedule()
        assertEquals(setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY), schedule.restDays)
        assertFalse(schedule.isLocked)
        assertEquals("Wed & Sun", schedule.formattedDaysSummary())
    }

    @Test
    fun requiresExactlyTwoRestDaysBeforeLocking() {
        val schedule = RestDaySchedule()
        assertIs<RestDayUpdateResult.InvalidSelection>(schedule.updateRestDays(setOf(DayOfWeek.MONDAY)))
        assertIs<RestDayUpdateResult.InvalidSelection>(
            schedule.updateRestDays(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
        )

        val valid = assertIs<RestDayUpdateResult.Success>(
            schedule.updateRestDays(setOf(DayOfWeek.TUESDAY, DayOfWeek.SATURDAY)),
        )
        assertEquals(setOf(DayOfWeek.TUESDAY, DayOfWeek.SATURDAY), valid.schedule.restDays)
    }

    @Test
    fun commitmentLockRejectsAllSubsequentModifications() {
        val unlocked = RestDaySchedule(restDays = setOf(DayOfWeek.THURSDAY, DayOfWeek.SUNDAY))
        val committed = assertIs<RestDayUpdateResult.Success>(unlocked.commitAndLock(epochDay = 20_500L))
        val lockedSchedule = committed.schedule

        assertTrue(lockedSchedule.isLocked)
        assertEquals(20_500L, lockedSchedule.committedAtEpochDay)

        // Attempting to change rest days MUST be rejected
        val editAttempt = lockedSchedule.updateRestDays(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
        assertIs<RestDayUpdateResult.Locked>(editAttempt)
        assertEquals(setOf(DayOfWeek.THURSDAY, DayOfWeek.SUNDAY), lockedSchedule.restDays)

        // Attempting to re-commit MUST also be rejected
        val recommitAttempt = lockedSchedule.commitAndLock(epochDay = 20_501L)
        assertIs<RestDayUpdateResult.Locked>(recommitAttempt)
    }
}
