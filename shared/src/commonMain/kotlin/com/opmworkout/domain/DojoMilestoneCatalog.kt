package com.opmworkout.domain

import kotlinx.serialization.Serializable

@Serializable
enum class MilestoneCategory(val label: String) {
    CONSISTENCY("Consistency"),
    STREAK("Streak"),
    DISTRICT("Z-City District"),
    RECOVERY("Recovery"),
}

data class MilestoneProgressStats(
    val totalWorkoutsCompleted: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val highestLevelReached: Int,
    val totalRestDaysProtected: Int,
)

data class DojoMilestone(
    val id: String,
    val name: String,
    val description: String,
    val category: MilestoneCategory,
    val iconKey: String,
    val requirementLabel: String,
    val isSatisfiedBy: (MilestoneProgressStats) -> Boolean,
)

/**
 * Deterministic, earned Dojo Milestones unlocked strictly through real workouts,
 * streak consistency, rest-day discipline, and Z-City district progression.
 * Zero RNG, zero loot boxes.
 */
object DojoMilestoneCatalog {
    val milestones: List<DojoMilestone> = listOf(
        DojoMilestone(
            id = "tatami_mat",
            name = "Sunny Tatami Mat",
            description = "Your Pocket Dojo opens its doors for the very first session.",
            category = MilestoneCategory.CONSISTENCY,
            iconKey = "milestone_tatami_mat",
            requirementLabel = "Complete 1 workout",
            isSatisfiedBy = { it.totalWorkoutsCompleted >= 1 },
        ),
        DojoMilestone(
            id = "red_running_shoes",
            name = "Turbo Red Sneakers",
            description = "Broken in for light, conversational Zone-2 riverside miles.",
            category = MilestoneCategory.STREAK,
            iconKey = "milestone_red_sneakers",
            requirementLabel = "Reach a 3-day streak",
            isSatisfiedBy = { it.longestStreak >= 3 },
        ),
        DojoMilestone(
            id = "pullup_bar",
            name = "Iron Pull-Up Bar",
            description = "Mounted in the dojo frame — the 5th pillar of balanced shoulders.",
            category = MilestoneCategory.DISTRICT,
            iconKey = "milestone_pullup_bar",
            requirementLabel = "Reach Level 2 · Quiet Alleyway",
            isSatisfiedBy = { it.highestLevelReached >= 2 },
        ),
        DojoMilestone(
            id = "matcha_tea_set",
            name = "Cozy Matcha Tea Set",
            description = "Earned by honoring your locked recovery days without guilt.",
            category = MilestoneCategory.RECOVERY,
            iconKey = "milestone_matcha_tea",
            requirementLabel = "Protect 2 locked rest days",
            isSatisfiedBy = { it.totalRestDaysProtected >= 2 },
        ),
        DojoMilestone(
            id = "golden_streak_trophy",
            name = "Golden Flame Trophy",
            description = "One full week of unbroken training and protected rest.",
            category = MilestoneCategory.STREAK,
            iconKey = "milestone_streak_trophy",
            requirementLabel = "Reach a 7-day streak",
            isSatisfiedBy = { it.longestStreak >= 7 },
        ),
        DojoMilestone(
            id = "dojo_spirit_towel",
            name = "Dojo Spirit Towel",
            description = "Ten honest sessions in the books — real habit momentum.",
            category = MilestoneCategory.CONSISTENCY,
            iconKey = "milestone_spirit_towel",
            requirementLabel = "Complete 10 workouts",
            isSatisfiedBy = { it.totalWorkoutsCompleted >= 10 },
        ),
        DojoMilestone(
            id = "hero_cape_rack",
            name = "Crimson Cape Rack",
            description = "Half-Saitama unlocked: 50 reps across every pillar plus a 5K run.",
            category = MilestoneCategory.DISTRICT,
            iconKey = "milestone_cape_rack",
            requirementLabel = "Reach Level 5 · Half-Saitama Park",
            isSatisfiedBy = { it.highestLevelReached >= 5 },
        ),
        DojoMilestone(
            id = "sunset_lantern",
            name = "Z-City Paper Lantern",
            description = "Two solid weeks of relentless, sustainable consistency.",
            category = MilestoneCategory.STREAK,
            iconKey = "milestone_sunset_lantern",
            requirementLabel = "Reach a 14-day streak",
            isSatisfiedBy = { it.longestStreak >= 14 },
        ),
        DojoMilestone(
            id = "hero_plaza_banner",
            name = "Hero Plaza Banner",
            description = "80 reps of calm composure beneath the Hero Association tower.",
            category = MilestoneCategory.DISTRICT,
            iconKey = "milestone_plaza_banner",
            requirementLabel = "Reach Level 8 · Hero Plaza",
            isSatisfiedBy = { it.highestLevelReached >= 8 },
        ),
        DojoMilestone(
            id = "limit_breaker_scroll",
            name = "Limit-Breaker Scroll",
            description = "Hand-brushed dojo scroll: 100 Push, 100 Pull, 100 Core, 100 Squats, 10K.",
            category = MilestoneCategory.DISTRICT,
            iconKey = "milestone_limit_scroll",
            requirementLabel = "Reach Level 10 · Sky Limit Summit",
            isSatisfiedBy = { it.highestLevelReached >= 10 },
        ),
    )

    fun byId(id: String): DojoMilestone? = milestones.firstOrNull { it.id == id }

    fun evaluateUnlockedIds(
        existingUnlockedIds: Collection<String>,
        stats: MilestoneProgressStats,
    ): List<String> {
        val current = existingUnlockedIds.toMutableSet()
        for (milestone in milestones) {
            if (milestone.isSatisfiedBy(stats)) {
                current.add(milestone.id)
            }
        }
        return milestones.map { it.id }.filter { it in current }
    }

    fun newlyUnlocked(
        previousUnlockedIds: Collection<String>,
        stats: MilestoneProgressStats,
    ): List<DojoMilestone> {
        val before = previousUnlockedIds.toSet()
        return milestones.filter { it.id !in before && it.isSatisfiedBy(stats) }
    }
}
