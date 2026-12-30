package com.opmworkout

import com.opmworkout.domain.CalendarDate
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.WorkoutCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class WorkoutCatalogTest {

    @Test
    fun catalogHasExactlyTenBalancedLevelsAndDistricts() {
        assertEquals(10, WorkoutCatalog.levels.size)
        WorkoutCatalog.levels.forEachIndexed { index, spec ->
            val expectedLevel = index + 1
            assertEquals(expectedLevel, spec.level)
            assertEquals(expectedLevel, spec.district.level)
            assertTrue(spec.district.name.isNotBlank())
            assertEquals(5, spec.pillars.size)

            // Push, Pull, Core smoothly scale 10..100 by +10 per level
            val expectedMainReps = expectedLevel * 10
            assertEquals(expectedMainReps, spec.push.targetReps, "Push reps mismatch at L$expectedLevel")
            assertEquals(expectedMainReps, spec.pull.targetReps, "Pull reps mismatch at L$expectedLevel")
            assertEquals(expectedMainReps, spec.core.targetReps, "Core reps mismatch at L$expectedLevel")

            // Set breakdown product equals target reps for strength pillars
            assertEquals(spec.push.targetReps, spec.push.setPrescription.sets * spec.push.setPrescription.repsPerSet)
            assertEquals(spec.pull.targetReps, spec.pull.setPrescription.sets * spec.pull.setPrescription.repsPerSet)
            assertEquals(spec.core.targetReps, spec.core.setPrescription.sets * spec.core.setPrescription.repsPerSet)
            assertEquals(spec.legs.targetReps, spec.legs.setPrescription.sets * spec.legs.setPrescription.repsPerSet)

            // Cardio scales 1.0 km -> 10.0 km and has an indoor low-impact swap
            assertEquals(expectedLevel.toDouble(), spec.cardio.distanceKm)
            assertNotNull(spec.cardio.indoorMinutes)
            assertNotNull(spec.pull.swapName)
            assertNotNull(spec.core.swapName)
            assertNotNull(spec.cardio.swapName)
        }

        // Verify Level 1 & Level 10 highlights
        val l1 = WorkoutCatalog.level(1)
        assertEquals("Class C Rookie", l1.heroRank)
        assertEquals("Apartment Balcony", l1.district.name)
        assertEquals(15, l1.legs.targetReps)

        val l5 = WorkoutCatalog.level(5)
        assertEquals("Half-Saitama Park", l5.district.name)
        assertEquals(50, l5.legs.targetReps)

        val l10 = WorkoutCatalog.level(10)
        assertEquals("Class S Limit Breaker", l10.heroRank)
        assertEquals("Sky Limit Summit", l10.district.name)
        assertEquals(100, l10.push.targetReps)
        assertEquals(100, l10.pull.targetReps)
        assertEquals(100, l10.core.targetReps)
        assertEquals(100, l10.legs.targetReps)
        assertEquals(10.0, l10.cardio.distanceKm)
    }

    @Test
    fun calendarDateRoundTripsWithEpochDayAndWeekday() {
        // 1970-01-01 = epoch day 0 = Thursday
        assertEquals(0L, CalendarDate.dateToEpochDay(1970, 1, 1))
        assertEquals(DayOfWeek.THURSDAY, DayOfWeek.fromEpochDay(0L))
        assertEquals(CalendarDate(1970, 1, 1), CalendarDate.fromEpochDay(0L))

        // 2026-12-30 = Wednesday
        val dec30 = CalendarDate.dateToEpochDay(2026, 12, 30)
        assertEquals(CalendarDate(2026, 12, 30), CalendarDate.fromEpochDay(dec30))
        assertEquals(DayOfWeek.WEDNESDAY, DayOfWeek.fromEpochDay(dec30))

        // Verify exerciseFor covers every PillarType
        val l3 = WorkoutCatalog.level(3)
        PillarType.ordered.forEach { pillar ->
            assertEquals(pillar, l3.exerciseFor(pillar).pillar)
        }
    }
}
