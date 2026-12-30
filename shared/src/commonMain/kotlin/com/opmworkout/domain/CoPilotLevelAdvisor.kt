package com.opmworkout.domain

enum class CoPilotRecommendationType {
    NONE,
    LEVEL_UP_FAST_TRACK,
    LEVEL_UP_STANDARD,
    RECOVERY_STEP_DOWN,
}

data class CoPilotRecommendation(
    val type: CoPilotRecommendationType,
    val currentLevel: Int,
    val suggestedLevel: Int,
    val title: String,
    val reason: String,
    val sessionsAtCurrentLevel: Int,
    val targetSessionsForStandard: Int = CoPilotLevelAdvisor.STANDARD_SESSION_THRESHOLD,
)

/**
 * Pure Co-Pilot Level-Up advisor combining objective training sessions completed at the
 * current level with the user's subjective 1-tap Effort Check-in ratings.
 *
 * The user ALWAYS decides whether to accept, stay put, or manually switch levels.
 */
object CoPilotLevelAdvisor {
    const val FAST_TRACK_SESSION_THRESHOLD: Int = 5
    const val FAST_TRACK_TOO_EASY_COUNT: Int = 3
    const val STANDARD_SESSION_THRESHOLD: Int = 10
    const val CONSECUTIVE_TOUGH_THRESHOLD: Int = 2
    const val SNOOZE_SESSION_DELTA: Int = 3

    fun evaluate(
        currentLevel: Int,
        levelEnteredAtEpochDay: Long?,
        coPilotSnoozeUntilSessionCount: Int,
        logsByEpochDay: Map<Long, CompletedWorkoutLog>,
    ): CoPilotRecommendation? {
        val sessionsAtLevel = logsByEpochDay.values
            .filter { log ->
                log.isFullTrainingCompletion &&
                    log.level == currentLevel &&
                    (levelEnteredAtEpochDay == null || log.epochDay >= levelEnteredAtEpochDay)
            }
            .sortedBy { it.epochDay }

        val sessionCount = sessionsAtLevel.size
        if (sessionCount == 0) return null
        if (sessionCount < coPilotSnoozeUntilSessionCount) return null

        val ratedSessions = sessionsAtLevel.filter { it.effortRating != null }
        val recentTwoRatings = ratedSessions.takeLast(CONSECUTIVE_TOUGH_THRESHOLD).map { it.effortRating }
        val latestRating = ratedSessions.lastOrNull()?.effortRating

        // 1. Kind Recovery check-in: 2+ consecutive "Tough!" ratings
        if (
            currentLevel > WorkoutCatalog.MIN_LEVEL &&
            recentTwoRatings.size >= CONSECUTIVE_TOUGH_THRESHOLD &&
            recentTwoRatings.all { it == EffortRating.TOUGH }
        ) {
            val targetLevel = currentLevel - 1
            val targetRank = WorkoutCatalog.level(targetLevel).heroRank
            return CoPilotRecommendation(
                type = CoPilotRecommendationType.RECOVERY_STEP_DOWN,
                currentLevel = currentLevel,
                suggestedLevel = targetLevel,
                title = "Want an easier groove?",
                reason = "Your last 2 workouts felt Tough! You can stay here and consolidate, or step down to Level $targetLevel ($targetRank) with zero streak penalty.",
                sessionsAtCurrentLevel = sessionCount,
            )
        }

        // Cannot level up beyond Level 10
        if (currentLevel >= WorkoutCatalog.MAX_LEVEL) return null

        val nextLevel = currentLevel + 1
        val nextRank = WorkoutCatalog.level(nextLevel).heroRank

        // 2. Fast-Track Level-Up: 5+ sessions AND 3+ "Too Easy" in recent 5 rated sessions AND latest != TOUGH
        val recentFiveRatings = ratedSessions.takeLast(5).map { it.effortRating }
        val recentTooEasyCount = recentFiveRatings.count { it == EffortRating.TOO_EASY }
        if (
            sessionCount >= FAST_TRACK_SESSION_THRESHOLD &&
            recentTooEasyCount >= FAST_TRACK_TOO_EASY_COUNT &&
            latestRating != EffortRating.TOUGH
        ) {
            return CoPilotRecommendation(
                type = CoPilotRecommendationType.LEVEL_UP_FAST_TRACK,
                currentLevel = currentLevel,
                suggestedLevel = nextLevel,
                title = "Ready to Level Up?",
                reason = "$sessionCount sessions completed at Level $currentLevel + $recentTooEasyCount rated Too Easy! Ready to advance to Level $nextLevel ($nextRank)?",
                sessionsAtCurrentLevel = sessionCount,
            )
        }

        // 3. Standard Level-Up: 10+ sessions at current level without consecutive Tough! ratings
        if (
            sessionCount >= STANDARD_SESSION_THRESHOLD &&
            latestRating != EffortRating.TOUGH
        ) {
            return CoPilotRecommendation(
                type = CoPilotRecommendationType.LEVEL_UP_STANDARD,
                currentLevel = currentLevel,
                suggestedLevel = nextLevel,
                title = "Ready for Level $nextLevel?",
                reason = "$sessionCount solid sessions completed at Level $currentLevel — your joints and stamina are ready for $nextRank whenever you say go!",
                sessionsAtCurrentLevel = sessionCount,
            )
        }

        return null
    }
}
