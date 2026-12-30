package com.opmworkout.domain

enum class DayStatus {
    COMPLETED,
    REST_PROTECTED,
    REST_BONUS_COMPLETED,
    TODAY_PENDING,
    MISSED,
    UPCOMING,
}

data class CalendarDayEntry(
    val epochDay: Long,
    val dayOfWeek: DayOfWeek,
    val date: CalendarDate,
    val status: DayStatus,
    val log: CompletedWorkoutLog? = null,
)

data class StreakSummary(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalWorkoutsCompleted: Int,
    val totalRestDaysProtected: Int,
    val isTodayRestDay: Boolean,
    val isTodayCompleted: Boolean,
    val isStreakAtRisk: Boolean,
    val weeklyStrip: List<CalendarDayEntry>,
    val recentMonthGrid: List<CalendarDayEntry>,
)

/**
 * Pure domain streak calculator.
 *
 * Key invariant: committed rest days NEVER break an active streak and count as
 * recovery-protected streak days once a streak is active.
 */
object StreakEngine {

    fun compute(
        todayEpochDay: Long,
        restSchedule: RestDaySchedule,
        logsByEpochDay: Map<Long, CompletedWorkoutLog>,
        historyDays: Int = 28,
    ): StreakSummary {
        val completedTrainingDays = logsByEpochDay.values
            .filter { it.isFullTrainingCompletion && it.epochDay <= todayEpochDay }
            .map { it.epochDay }
            .toSet()

        val earliestTrainingDay = completedTrainingDays.minOrNull()
        val isTodayRestDay = restSchedule.isRestDay(todayEpochDay)
        val isTodayTrainingCompleted = todayEpochDay in completedTrainingDays
        val isTodayCompleted = isTodayTrainingCompleted || isTodayRestDay

        // Scan chronologically from the earliest training day up to today to get
        // exact currentStreak, longestStreak, and total protected rest days.
        var longestStreak = 0
        var runningStreak = 0
        var streakBeforeToday = 0
        var protectedRestDays = 0

        if (earliestTrainingDay != null) {
            for (day in earliestTrainingDay..todayEpochDay) {
                val isRest = restSchedule.isRestDay(day)
                val trained = day in completedTrainingDays

                if (day == todayEpochDay) {
                    streakBeforeToday = runningStreak
                }

                when {
                    trained -> {
                        runningStreak += 1
                        if (runningStreak > longestStreak) longestStreak = runningStreak
                    }
                    isRest -> {
                        if (runningStreak > 0) {
                            runningStreak += 1
                            protectedRestDays += 1
                            if (runningStreak > longestStreak) longestStreak = runningStreak
                        }
                    }
                    day == todayEpochDay -> {
                        // Today is a pending training day; do not zero out the active streak yet!
                        // Keep streakBeforeToday alive until the day passes.
                    }
                    else -> {
                        runningStreak = 0
                    }
                }
            }
        }

        val currentStreak = when {
            earliestTrainingDay == null -> 0
            !isTodayRestDay && !isTodayTrainingCompleted -> streakBeforeToday
            else -> runningStreak
        }

        val isStreakAtRisk = !isTodayRestDay && !isTodayTrainingCompleted && currentStreak > 0

        val earliestLoggedDay = logsByEpochDay.keys.minOrNull()
        val journeyStartEpochDay = listOfNotNull(
            restSchedule.committedAtEpochDay,
            earliestLoggedDay,
        ).minOrNull() ?: todayEpochDay

        // Current Monday..Sunday week strip
        val todayDow = DayOfWeek.fromEpochDay(todayEpochDay)
        val mondayEpochDay = todayEpochDay - (todayDow.isoDayNumber - 1).toLong()
        val weeklyStrip = (0L..6L).map { offset ->
            val day = mondayEpochDay + offset
            buildDayEntry(
                epochDay = day,
                todayEpochDay = todayEpochDay,
                journeyStartEpochDay = journeyStartEpochDay,
                restSchedule = restSchedule,
                logsByEpochDay = logsByEpochDay,
                highlightAllScheduledRestDays = true,
            )
        }

        val gridLength = historyDays.coerceAtLeast(7)
        val gridStart = todayEpochDay - (gridLength - 1).toLong()
        val recentMonthGrid = (gridStart..todayEpochDay).map { day ->
            buildDayEntry(
                epochDay = day,
                todayEpochDay = todayEpochDay,
                journeyStartEpochDay = journeyStartEpochDay,
                restSchedule = restSchedule,
                logsByEpochDay = logsByEpochDay,
                highlightAllScheduledRestDays = false,
            )
        }

        return StreakSummary(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalWorkoutsCompleted = completedTrainingDays.size,
            totalRestDaysProtected = protectedRestDays,
            isTodayRestDay = isTodayRestDay,
            isTodayCompleted = isTodayCompleted,
            isStreakAtRisk = isStreakAtRisk,
            weeklyStrip = weeklyStrip,
            recentMonthGrid = recentMonthGrid,
        )
    }

    private fun buildDayEntry(
        epochDay: Long,
        todayEpochDay: Long,
        journeyStartEpochDay: Long,
        restSchedule: RestDaySchedule,
        logsByEpochDay: Map<Long, CompletedWorkoutLog>,
        highlightAllScheduledRestDays: Boolean,
    ): CalendarDayEntry {
        val log = logsByEpochDay[epochDay]
        val isRest = restSchedule.isRestDay(epochDay)
        val isBeforeJourneyStart = epochDay < journeyStartEpochDay
        val status = when {
            log != null && log.isFullTrainingCompletion -> DayStatus.COMPLETED
            isRest && log != null && log.restRecoveryCheckedIds.isNotEmpty() -> DayStatus.REST_BONUS_COMPLETED
            isRest && (highlightAllScheduledRestDays || !isBeforeJourneyStart) -> DayStatus.REST_PROTECTED
            epochDay > todayEpochDay -> DayStatus.UPCOMING
            isBeforeJourneyStart -> DayStatus.UPCOMING
            epochDay == todayEpochDay -> DayStatus.TODAY_PENDING
            else -> DayStatus.MISSED
        }
        return CalendarDayEntry(
            epochDay = epochDay,
            dayOfWeek = DayOfWeek.fromEpochDay(epochDay),
            date = CalendarDate.fromEpochDay(epochDay),
            status = status,
            log = log,
        )
    }
}
