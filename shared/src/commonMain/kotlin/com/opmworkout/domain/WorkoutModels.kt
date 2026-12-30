package com.opmworkout.domain

import kotlinx.serialization.Serializable

/**
 * Post-workout 1-tap effort check-in powering the Co-Pilot Level-Up advisor.
 */
@Serializable
enum class EffortRating(
    val label: String,
    val subtitle: String,
) {
    TOO_EASY("Too Easy", "Plenty left in the tank"),
    JUST_RIGHT("Just Right", "Clean form, solid sweat"),
    TOUGH("Tough!", "Extra heavy or fatiguing"),
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

/**
 * Persisted record of a completed workout day or optional cozy rest-day recovery bonus.
 */
@Serializable
data class CompletedWorkoutLog(
    val epochDay: Long,
    val level: Int,
    val completedPillars: Set<PillarType> = emptySet(),
    val effortRating: EffortRating? = null,
    val isRestDayBonus: Boolean = false,
    val restRecoveryCheckedIds: Set<String> = emptySet(),
    val earnedMilestoneIds: List<String> = emptyList(),
    val durationMinutes: Int = 0,
) {
    val isFullTrainingCompletion: Boolean
        get() = !isRestDayBonus && completedPillars.containsAll(PillarType.ordered)
}

/**
 * Active in-progress training session for a single day.
 */
@Serializable
data class ActiveWorkoutSession(
    val epochDay: Long,
    val level: Int,
    val selectedPillar: PillarType = PillarType.PUSH,
    val completedSetsByPillar: Map<PillarType, Int> = emptyMap(),
    val sessionUseNoEquipmentPull: Boolean = false,
    val sessionUseClassicSitUps: Boolean = false,
    val sessionUseIndoorCardio: Boolean = false,
    val restTimerRemainingSeconds: Int = 0,
    val restTimerTotalSeconds: Int = 60,
    val isRestTimerRunning: Boolean = false,
    val startedAtMillis: Long = 0L,
) {
    fun completedSetsFor(pillar: PillarType): Int = completedSetsByPillar[pillar] ?: 0

    fun totalSetsFor(pillar: PillarType, levelSpec: WorkoutLevel): Int =
        levelSpec.exerciseFor(pillar).setPrescription.sets.coerceAtLeast(1)

    fun isPillarComplete(pillar: PillarType, levelSpec: WorkoutLevel): Boolean =
        completedSetsFor(pillar) >= totalSetsFor(pillar, levelSpec)

    fun completedPillars(levelSpec: WorkoutLevel): Set<PillarType> =
        PillarType.ordered.filter { isPillarComplete(it, levelSpec) }.toSet()

    fun completedPillarCount(levelSpec: WorkoutLevel): Int =
        completedPillars(levelSpec).size

    fun totalSetCount(levelSpec: WorkoutLevel): Int =
        PillarType.ordered.sumOf { totalSetsFor(it, levelSpec) }

    fun completedSetCount(levelSpec: WorkoutLevel): Int =
        PillarType.ordered.sumOf {
            completedSetsFor(it).coerceAtMost(totalSetsFor(it, levelSpec))
        }

    fun progressFraction(levelSpec: WorkoutLevel): Float {
        val total = totalSetCount(levelSpec)
        if (total <= 0) return 0f
        return (completedSetCount(levelSpec).toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }

    fun isAllComplete(levelSpec: WorkoutLevel): Boolean =
        PillarType.ordered.all { isPillarComplete(it, levelSpec) }

    fun toggleSet(pillar: PillarType, setIndex: Int, levelSpec: WorkoutLevel): ActiveWorkoutSession {
        val total = totalSetsFor(pillar, levelSpec)
        val clampedIndex = setIndex.coerceIn(0, total - 1)
        val current = completedSetsFor(pillar).coerceIn(0, total)
        val nextCount = if (clampedIndex < current) clampedIndex else clampedIndex + 1
        val updatedMap = completedSetsByPillar.toMutableMap().apply {
            this[pillar] = nextCount.coerceIn(0, total)
        }
        return copy(completedSetsByPillar = updatedMap)
    }

    fun completeNextSet(pillar: PillarType, levelSpec: WorkoutLevel): ActiveWorkoutSession {
        val total = totalSetsFor(pillar, levelSpec)
        val current = completedSetsFor(pillar).coerceIn(0, total)
        val updatedMap = completedSetsByPillar.toMutableMap().apply {
            this[pillar] = (current + 1).coerceAtMost(total)
        }
        return copy(completedSetsByPillar = updatedMap)
    }

    fun completePillar(pillar: PillarType, levelSpec: WorkoutLevel): ActiveWorkoutSession {
        val total = totalSetsFor(pillar, levelSpec)
        val updatedMap = completedSetsByPillar.toMutableMap().apply {
            this[pillar] = total
        }
        return copy(completedSetsByPillar = updatedMap)
    }
}

/**
 * Persisted user preferences and Co-Pilot pacing metadata.
 */
@Serializable
data class AppPreferences(
    val currentLevel: Int = WorkoutCatalog.MIN_LEVEL,
    val highestLevelReached: Int = WorkoutCatalog.MIN_LEVEL,
    val hasCompletedOnboarding: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val useSpineSafeCore: Boolean = true,
    val useNoEquipmentPull: Boolean = false,
    val useIndoorCardio: Boolean = false,
    val useMiles: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val reduceMotion: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val seenClassicSitUpsTip: Boolean = false,
    val levelEnteredAtEpochDay: Long? = null,
    val coPilotSnoozeUntilSessionCount: Int = 0,
)
