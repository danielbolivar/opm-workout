package com.opmworkout.domain

import kotlinx.serialization.Serializable

/**
 * Result of attempting to edit or commit the user's 2 weekly rest days.
 */
sealed interface RestDayUpdateResult {
    data class Success(val schedule: RestDaySchedule) : RestDayUpdateResult
    data class Locked(
        val message: String = "Your 2 rest days are permanently locked to protect your discipline.",
    ) : RestDayUpdateResult

    data class InvalidSelection(val message: String) : RestDayUpdateResult
}

/**
 * Holds the user's 2 variable weekly rest days and enforces the Commitment Lock invariant:
 * once [isLocked] is true, any attempt to modify [restDays] or re-commit is rejected.
 */
@Serializable
data class RestDaySchedule(
    val restDays: Set<DayOfWeek> = DEFAULT_REST_DAYS,
    val isLocked: Boolean = false,
    val committedAtEpochDay: Long? = null,
) {
    val sortedRestDays: List<DayOfWeek>
        get() = restDays.sortedBy { it.isoDayNumber }

    fun isRestDay(dayOfWeek: DayOfWeek): Boolean = dayOfWeek in restDays

    fun isRestDay(epochDay: Long): Boolean = DayOfWeek.fromEpochDay(epochDay) in restDays

    fun updateRestDays(newDays: Set<DayOfWeek>): RestDayUpdateResult {
        if (isLocked) {
            return RestDayUpdateResult.Locked()
        }
        if (newDays.size != REQUIRED_REST_DAYS_COUNT) {
            return RestDayUpdateResult.InvalidSelection(
                "Choose exactly $REQUIRED_REST_DAYS_COUNT rest days per week (selected ${newDays.size}).",
            )
        }
        return RestDayUpdateResult.Success(copy(restDays = newDays))
    }

    fun commitAndLock(epochDay: Long): RestDayUpdateResult {
        if (isLocked) {
            return RestDayUpdateResult.Locked("Your rest days are already committed and locked.")
        }
        if (restDays.size != REQUIRED_REST_DAYS_COUNT) {
            return RestDayUpdateResult.InvalidSelection(
                "Choose exactly $REQUIRED_REST_DAYS_COUNT rest days before committing.",
            )
        }
        return RestDayUpdateResult.Success(
            copy(
                isLocked = true,
                committedAtEpochDay = epochDay,
            ),
        )
    }

    fun formattedDaysSummary(): String =
        sortedRestDays.joinToString(" & ") { it.shortName }

    companion object {
        const val REQUIRED_REST_DAYS_COUNT: Int = 2

        /**
         * Smart default: Wednesday & Sunday splits the week into a 3-day block and 2-day block
         * so joints and shins never endure 5 consecutive running days.
         */
        val DEFAULT_REST_DAYS: Set<DayOfWeek> = setOf(DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY)
    }
}
