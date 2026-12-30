package com.opmworkout.data

import com.opmworkout.domain.ActiveWorkoutSession
import com.opmworkout.domain.AppPreferences
import com.opmworkout.domain.CompletedWorkoutLog
import com.opmworkout.domain.RestDaySchedule
import kotlinx.serialization.Serializable

/**
 * Root serializable snapshot persisted in [com.opmworkout.platform.KeyValueStorage].
 */
@Serializable
data class PersistedAppState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val preferences: AppPreferences = AppPreferences(),
    val restDaySchedule: RestDaySchedule = RestDaySchedule(),
    val workoutLogs: Map<Long, CompletedWorkoutLog> = emptyMap(),
    val unlockedMilestoneIds: List<String> = emptyList(),
    val activeSession: ActiveWorkoutSession? = null,
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION: Int = 1
    }
}
