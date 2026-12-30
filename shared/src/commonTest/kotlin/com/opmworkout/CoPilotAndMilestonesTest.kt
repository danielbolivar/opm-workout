package com.opmworkout

import com.opmworkout.domain.CoPilotLevelAdvisor
import com.opmworkout.domain.CoPilotRecommendationType
import com.opmworkout.domain.CompletedWorkoutLog
import com.opmworkout.domain.DojoMilestoneCatalog
import com.opmworkout.domain.EffortRating
import com.opmworkout.domain.MilestoneProgressStats
import com.opmworkout.domain.PillarType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CoPilotAndMilestonesTest {

    private fun log(day: Long, level: Int, rating: EffortRating?) = CompletedWorkoutLog(
        epochDay = day,
        level = level,
        completedPillars = PillarType.ordered.toSet(),
        effortRating = rating,
    )

    @Test
    fun fastTrackLevelUpTriggersAtFiveSessionsWithThreeTooEasy() {
        val logs = mapOf(
            100L to log(100L, 2, EffortRating.JUST_RIGHT),
            101L to log(101L, 2, EffortRating.TOO_EASY),
            102L to log(102L, 2, EffortRating.JUST_RIGHT),
            103L to log(103L, 2, EffortRating.TOO_EASY),
            104L to log(104L, 2, EffortRating.TOO_EASY),
        )

        val rec = CoPilotLevelAdvisor.evaluate(
            currentLevel = 2,
            levelEnteredAtEpochDay = 100L,
            coPilotSnoozeUntilSessionCount = 0,
            logsByEpochDay = logs,
        )

        assertNotNull(rec)
        assertEquals(CoPilotRecommendationType.LEVEL_UP_FAST_TRACK, rec.type)
        assertEquals(3, rec.suggestedLevel)
        assertEquals(5, rec.sessionsAtCurrentLevel)
    }

    @Test
    fun standardLevelUpTriggersAtTenSessionsWithSteadyRatings() {
        val logs = (1L..10L).associateWith { day ->
            log(day, level = 3, rating = EffortRating.JUST_RIGHT)
        }

        val rec = CoPilotLevelAdvisor.evaluate(
            currentLevel = 3,
            levelEnteredAtEpochDay = 1L,
            coPilotSnoozeUntilSessionCount = 0,
            logsByEpochDay = logs,
        )

        assertNotNull(rec)
        assertEquals(CoPilotRecommendationType.LEVEL_UP_STANDARD, rec.type)
        assertEquals(4, rec.suggestedLevel)
    }

    @Test
    fun twoConsecutiveToughRatingsSuggestKindRecoveryStepDown() {
        val logs = mapOf(
            10L to log(10L, 4, EffortRating.JUST_RIGHT),
            11L to log(11L, 4, EffortRating.TOUGH),
            12L to log(12L, 4, EffortRating.TOUGH),
        )

        val rec = CoPilotLevelAdvisor.evaluate(
            currentLevel = 4,
            levelEnteredAtEpochDay = 10L,
            coPilotSnoozeUntilSessionCount = 0,
            logsByEpochDay = logs,
        )

        assertNotNull(rec)
        assertEquals(CoPilotRecommendationType.RECOVERY_STEP_DOWN, rec.type)
        assertEquals(3, rec.suggestedLevel)
    }

    @Test
    fun snoozeSuppressesRecommendationUntilThresholdReached() {
        val logs = (1L..10L).associateWith { day ->
            log(day, level = 1, rating = EffortRating.TOO_EASY)
        }
        val suppressed = CoPilotLevelAdvisor.evaluate(
            currentLevel = 1,
            levelEnteredAtEpochDay = 1L,
            coPilotSnoozeUntilSessionCount = 13,
            logsByEpochDay = logs,
        )
        assertNull(suppressed)
    }

    @Test
    fun dojoMilestonesUnlockDeterministicallyFromRealProgress() {
        val initialStats = MilestoneProgressStats(
            totalWorkoutsCompleted = 1,
            currentStreak = 1,
            longestStreak = 1,
            highestLevelReached = 1,
            totalRestDaysProtected = 0,
        )
        val firstUnlock = DojoMilestoneCatalog.newlyUnlocked(emptyList(), initialStats)
        assertEquals(listOf("tatami_mat"), firstUnlock.map { it.id })

        val weekStats = MilestoneProgressStats(
            totalWorkoutsCompleted = 5,
            currentStreak = 7,
            longestStreak = 7,
            highestLevelReached = 2,
            totalRestDaysProtected = 2,
        )
        val nextUnlocks = DojoMilestoneCatalog.newlyUnlocked(listOf("tatami_mat"), weekStats).map { it.id }
        assertTrue("red_running_shoes" in nextUnlocks)
        assertTrue("pullup_bar" in nextUnlocks)
        assertTrue("matcha_tea_set" in nextUnlocks)
        assertTrue("golden_streak_trophy" in nextUnlocks)
    }
}
