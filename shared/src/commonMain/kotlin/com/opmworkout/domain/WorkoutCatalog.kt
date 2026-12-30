package com.opmworkout.domain

import kotlinx.serialization.Serializable

/**
 * The 5 balanced daily training pillars of the OPM Workout.
 */
@Serializable
enum class PillarType(
    val id: String,
    val shortCode: String,
    val displayName: String,
) {
    PUSH("push", "PUSH", "Push"),
    PULL("pull", "PULL", "Pull"),
    CORE("core", "CORE", "Core"),
    LEGS("legs", "LEGS", "Legs"),
    CARDIO("cardio", "RUN", "Cardio"),
    ;

    companion object {
        val ordered: List<PillarType> = entries
    }
}

/**
 * One of the 10 Z-City districts unlocked along the 10-Level Hero Ladder.
 */
data class ZCityDistrict(
    val level: Int,
    val name: String,
    val zoneCode: String,
    val atmosphere: String,
)

data class SetPrescription(
    val sets: Int,
    val repsPerSet: Int,
    val label: String,
    val restSeconds: Int = 60,
)

data class ExercisePrescription(
    val pillar: PillarType,
    val primaryName: String,
    val primarySubtitle: String,
    val targetReps: Int,
    val setPrescription: SetPrescription,
    val swapLabel: String? = null,
    val swapName: String? = null,
    val swapSubtitle: String? = null,
    val swapSafetyTip: String? = null,
    val distanceKm: Double? = null,
    val indoorMinutes: Int? = null,
    val bonusHoldLabel: String? = null,
) {
    fun formatDistance(useMiles: Boolean): String {
        val km = distanceKm ?: return ""
        return if (useMiles) {
            val milesTenths = ((km * 0.621371) * 10.0).toInt()
            val whole = milesTenths / 10
            val frac = milesTenths % 10
            "$whole.$frac mi"
        } else {
            val kmTenths = (km * 10.0).toInt()
            val whole = kmTenths / 10
            val frac = kmTenths % 10
            "$whole.$frac km"
        }
    }
}

data class WorkoutLevel(
    val level: Int,
    val heroRank: String,
    val rankBadgeCode: String,
    val district: ZCityDistrict,
    val tagline: String,
    val recommendedSplitSummary: String,
    val estimatedMinutes: String,
    val push: ExercisePrescription,
    val pull: ExercisePrescription,
    val core: ExercisePrescription,
    val legs: ExercisePrescription,
    val cardio: ExercisePrescription,
) {
    val pillars: List<ExercisePrescription>
        get() = listOf(push, pull, core, legs, cardio)

    fun exerciseFor(pillar: PillarType): ExercisePrescription = when (pillar) {
        PillarType.PUSH -> push
        PillarType.PULL -> pull
        PillarType.CORE -> core
        PillarType.LEGS -> legs
        PillarType.CARDIO -> cardio
    }
}

data class ActiveRecoveryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationLabel: String,
)

/**
 * Authoritative 10-Level Balanced OPM Workout Progression aligned with docs/WORKOUT_SCIENCE.md
 * and mapped to the 10 Z-City Districts.
 */
object WorkoutCatalog {
    const val MIN_LEVEL: Int = 1
    const val MAX_LEVEL: Int = 10

    val activeRecoveryChecklist: List<ActiveRecoveryItem> = listOf(
        ActiveRecoveryItem(
            id = "easy_walk",
            title = "10-Min Easy Walk",
            subtitle = "Gentle blood flow for calves, shins, and hips",
            durationLabel = "10 min",
        ),
        ActiveRecoveryItem(
            id = "calf_shin_stretch",
            title = "Calf & Shin Stretch",
            subtitle = "Light wall calf stretch + tibialis raises for happy shins",
            durationLabel = "4 min",
        ),
        ActiveRecoveryItem(
            id = "shoulder_mobility",
            title = "Shoulder & Thoracic Mobility",
            subtitle = "Open chest and shoulder blades after push & pull days",
            durationLabel = "4 min",
        ),
    )

    private const val CLASSIC_SITUPS_TIP =
        "Spine-safety tip: keep your chin neutral, avoid anchoring your feet tightly, and stop if your lower back pinches."

    val levels: List<WorkoutLevel> = listOf(
        buildLevel(
            level = 1,
            heroRank = "Class C Rookie",
            rankBadgeCode = "C-3",
            district = ZCityDistrict(
                level = 1,
                name = "Apartment Balcony",
                zoneCode = "Z-01",
                atmosphere = "Morning breeze above Z-City. Where every humble hero starts.",
            ),
            tagline = "First day in the dojo. Build clean form and easy rhythm.",
            splitSummary = "2×5 (Legs 3×5)",
            estimatedMinutes = "15–20 min",
            pushName = "Incline or Knee Push-ups",
            pushSub = "Hands on a sturdy table or knees down, full control",
            pushSets = SetPrescription(sets = 2, repsPerSet = 5, label = "2×5", restSeconds = 45),
            pullName = "High-Incline Table Rows",
            pullSub = "Chest to sturdy table edge, squeeze shoulder blades",
            pullSets = SetPrescription(sets = 2, repsPerSet = 5, label = "2×5", restSeconds = 45),
            coreName = "Dead Bugs",
            coreSub = "Slow, controlled lower-back neutral holds",
            coreSets = SetPrescription(sets = 2, repsPerSet = 5, label = "2×5", restSeconds = 45),
            coreBonusHold = null,
            legsName = "Bodyweight Squats",
            legsSub = "Chair-tap depth is totally welcome",
            legsSets = SetPrescription(sets = 3, repsPerSet = 5, label = "3×5", restSeconds = 45),
            cardioName = "Brisk Walk / Easy Jog",
            cardioSub = "Conversational pace — finish feeling energized",
            cardioKm = 1.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 2,
            heroRank = "Hero Applicant",
            rankBadgeCode = "C-2",
            district = ZCityDistrict(
                level = 2,
                name = "Quiet Alleyway",
                zoneCode = "Z-02",
                atmosphere = "Sunlit side streets, vending machines, and steady footsteps.",
            ),
            tagline = "Double the reps, smooth walk-jog intervals.",
            splitSummary = "4×5 (Legs 5×5)",
            estimatedMinutes = "20–25 min",
            pushName = "Incline or Knee Push-ups",
            pushSub = "Lower your incline angle slightly when reps feel crisp",
            pushSets = SetPrescription(sets = 4, repsPerSet = 5, label = "4×5", restSeconds = 45),
            pullName = "Incline Table Rows",
            pullSub = "Balanced back & rear-shoulder strength",
            pullSets = SetPrescription(sets = 4, repsPerSet = 5, label = "4×5", restSeconds = 45),
            coreName = "Dead Bugs + Plank",
            coreSub = "20 slow Dead Bugs + 20s front plank",
            coreSets = SetPrescription(sets = 4, repsPerSet = 5, label = "4×5", restSeconds = 45),
            coreBonusHold = "+ 20s Plank",
            legsName = "Bodyweight Squats",
            legsSub = "Smooth tempo, knees tracking over toes",
            legsSets = SetPrescription(sets = 5, repsPerSet = 5, label = "5×5", restSeconds = 45),
            cardioName = "Walk / Jog Intervals",
            cardioSub = "Mix easy jogging with brisk walking as needed",
            cardioKm = 2.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 3,
            heroRank = "Class C Patrol",
            rankBadgeCode = "C-1",
            district = ZCityDistrict(
                level = 3,
                name = "Riverside Track",
                zoneCode = "Z-03",
                atmosphere = "Grassy embankment path beside sparkling Z-City water.",
            ),
            tagline = "Standard push-ups and inverted rows enter the routine.",
            splitSummary = "3×10 or 6×5",
            estimatedMinutes = "25–30 min",
            pushName = "Standard Push-ups",
            pushSub = "Full plank body line (or low incline while building)",
            pushSets = SetPrescription(sets = 3, repsPerSet = 10, label = "3×10", restSeconds = 50),
            pullName = "Inverted Rows (Bent Knees)",
            pullSub = "Pull sternum toward bar or table with bent knees",
            pullSets = SetPrescription(sets = 3, repsPerSet = 10, label = "3×10", restSeconds = 50),
            coreName = "Bird-Dogs + Plank",
            coreSub = "30 Bird-Dogs (2s pause each) + 30s plank",
            coreSets = SetPrescription(sets = 3, repsPerSet = 10, label = "3×10", restSeconds = 45),
            coreBonusHold = "+ 30s Plank",
            legsName = "Bodyweight Squats",
            legsSub = "Controlled descent, stand tall every rep",
            legsSets = SetPrescription(sets = 5, repsPerSet = 7, label = "5×7", restSeconds = 50),
            cardioName = "Easy Conversational Jog",
            cardioSub = "Keep effort in Zone 2 — able to speak full sentences",
            cardioKm = 3.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 4,
            heroRank = "Class B Contender",
            rankBadgeCode = "B-2",
            district = ZCityDistrict(
                level = 4,
                name = "Downtown Bridge",
                zoneCode = "Z-04",
                atmosphere = "Steel arches crossing the river into central Z-City.",
            ),
            tagline = "Solid dojo base — ready to hit the halfway landmark next.",
            splitSummary = "4×10 (Legs 3×15)",
            estimatedMinutes = "30–35 min",
            pushName = "Standard Push-ups",
            pushSub = "Elbows ~45°, full lockout at the top",
            pushSets = SetPrescription(sets = 4, repsPerSet = 10, label = "4×10", restSeconds = 55),
            pullName = "Inverted Rows (Bent Knees)",
            pullSub = "Pause briefly at the top of each row",
            pullSets = SetPrescription(sets = 4, repsPerSet = 10, label = "4×10", restSeconds = 55),
            coreName = "Dead Bugs + Tucked Hollow",
            coreSub = "40 Dead Bugs + 45s tucked hollow hold",
            coreSets = SetPrescription(sets = 4, repsPerSet = 10, label = "4×10", restSeconds = 50),
            coreBonusHold = "+ 45s Tucked Hollow",
            legsName = "Bodyweight Squats",
            legsSub = "Steady rhythm, full hip extension",
            legsSets = SetPrescription(sets = 3, repsPerSet = 15, label = "3×15", restSeconds = 55),
            cardioName = "Easy Zone-2 Run",
            cardioSub = "Light footstrike, relaxed shoulders",
            cardioKm = 4.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 5,
            heroRank = "Class B Striker",
            rankBadgeCode = "B-1",
            district = ZCityDistrict(
                level = 5,
                name = "Half-Saitama Park",
                zoneCode = "Z-05",
                atmosphere = "Wide green park with outdoor pull-up bars and a crisp 5K loop.",
            ),
            tagline = "Half-Saitama milestone! 50 reps across the board + a 5K run.",
            splitSummary = "5×10",
            estimatedMinutes = "35–45 min",
            pushName = "Standard Push-ups",
            pushSub = "Crisp sets of 10 with zero sagging hips",
            pushSets = SetPrescription(sets = 5, repsPerSet = 10, label = "5×10", restSeconds = 60),
            pullName = "Inverted Rows or Chin-ups Mix",
            pullSub = "50 straight-leg rows OR 15 chin-ups + 35 rows",
            pullSets = SetPrescription(sets = 5, repsPerSet = 10, label = "5×10", restSeconds = 60),
            coreName = "Dead Bugs / Bird-Dogs + Planks",
            coreSub = "50 alternating reps + 2×30s front plank",
            coreSets = SetPrescription(sets = 5, repsPerSet = 10, label = "5×10", restSeconds = 50),
            coreBonusHold = "+ 2×30s Plank",
            legsName = "Bodyweight Squats",
            legsSub = "Clean depth, steady breathing",
            legsSets = SetPrescription(sets = 5, repsPerSet = 10, label = "5×10", restSeconds = 60),
            cardioName = "Steady 5K Run",
            cardioSub = "Classic 5.0 km loop around Half-Saitama Park",
            cardioKm = 5.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 6,
            heroRank = "Class A Challenger",
            rankBadgeCode = "A-3",
            district = ZCityDistrict(
                level = 6,
                name = "Sunset Rooftops",
                zoneCode = "Z-06",
                atmosphere = "Amber skyline over Z-City where endurance turns effortless.",
            ),
            tagline = "Past halfway. Side planks and vertical pulling build armor.",
            splitSummary = "6×10 or 4×15",
            estimatedMinutes = "45–50 min",
            pushName = "Standard Push-ups",
            pushSub = "Keep every rep identical from set 1 to set 6",
            pushSets = SetPrescription(sets = 6, repsPerSet = 10, label = "6×10", restSeconds = 60),
            pullName = "Rows or Pull-ups Mix",
            pullSub = "60 inverted rows OR 25 chin-ups/pull-ups + 35 rows",
            pullSets = SetPrescription(sets = 6, repsPerSet = 10, label = "6×10", restSeconds = 60),
            coreName = "Hollow Rocks / Dead Bugs + Side Plank",
            coreSub = "60 spine-safe reps + 2×30s side plank",
            coreSets = SetPrescription(sets = 6, repsPerSet = 10, label = "6×10", restSeconds = 50),
            coreBonusHold = "+ 2×30s Side Plank",
            legsName = "Bodyweight Squats",
            legsSub = "Smooth, elastic rhythm",
            legsSets = SetPrescription(sets = 4, repsPerSet = 15, label = "4×15", restSeconds = 60),
            cardioName = "Aerobic Riverside Run",
            cardioSub = "6.0 km conversational aerobic cruise",
            cardioKm = 6.0,
            cardioSets = 1,
        ),
        buildLevel(
            level = 7,
            heroRank = "Class A Vanguard",
            rankBadgeCode = "A-2",
            district = ZCityDistrict(
                level = 7,
                name = "Ghost Quarter",
                zoneCode = "Z-07",
                atmosphere = "Silent abandoned district — zero distractions, pure focus.",
            ),
            tagline = "High-volume hero stamina. Split long runs anytime if helpful.",
            splitSummary = "7×10 or 5×14",
            estimatedMinutes = "50–55 min",
            pushName = "Standard Push-ups",
            pushSub = "Spread across the day or finish in 7 focused sets",
            pushSets = SetPrescription(sets = 7, repsPerSet = 10, label = "7×10", restSeconds = 60),
            pullName = "Rows or Pull-ups Mix",
            pullSub = "70 inverted rows OR 35 pull-ups + 35 rows",
            pullSets = SetPrescription(sets = 7, repsPerSet = 10, label = "7×10", restSeconds = 60),
            coreName = "Dead Bugs / McGill Curl-ups",
            coreSub = "70 spine-safe reps + 2×45s hollow hold",
            coreSets = SetPrescription(sets = 7, repsPerSet = 10, label = "7×10", restSeconds = 50),
            coreBonusHold = "+ 2×45s Hollow Hold",
            legsName = "Bodyweight Squats",
            legsSub = "Strong quads, soft knees on every lock",
            legsSets = SetPrescription(sets = 5, repsPerSet = 14, label = "5×14", restSeconds = 60),
            cardioName = "Aerobic Endurance Run",
            cardioSub = "7.0 km steady run (may split 3.5 km AM + 3.5 km PM)",
            cardioKm = 7.0,
            cardioSets = 2,
        ),
        buildLevel(
            level = 8,
            heroRank = "Class A Elite",
            rankBadgeCode = "A-1",
            district = ZCityDistrict(
                level = 8,
                name = "Hero Plaza",
                zoneCode = "Z-08",
                atmosphere = "Grand central square beneath the Hero Association tower.",
            ),
            tagline = "80 reps of pure composure. Strong joints, calm breath.",
            splitSummary = "8×10 or 4×20",
            estimatedMinutes = "55–65 min",
            pushName = "Standard Push-ups",
            pushSub = "Clean 4×20 or 8×10 sets — never sacrifice form",
            pushSets = SetPrescription(sets = 4, repsPerSet = 20, label = "4×20", restSeconds = 60),
            pullName = "Rows or Pull-ups Mix",
            pullSub = "80 inverted rows OR 45 pull-ups + 35 rows",
            pullSets = SetPrescription(sets = 8, repsPerSet = 10, label = "8×10", restSeconds = 60),
            coreName = "Hollow Rocks / McGill Curl-ups",
            coreSub = "80 spine-safe reps + 2×45s side plank",
            coreSets = SetPrescription(sets = 4, repsPerSet = 20, label = "4×20", restSeconds = 55),
            coreBonusHold = "+ 2×45s Side Plank",
            legsName = "Bodyweight Squats",
            legsSub = "Crisp 4×20 sets with controlled tempo",
            legsSets = SetPrescription(sets = 4, repsPerSet = 20, label = "4×20", restSeconds = 60),
            cardioName = "Aerobic Distance Run",
            cardioSub = "8.0 km steady pace (splittable 4 km + 4 km)",
            cardioKm = 8.0,
            cardioSets = 2,
        ),
        buildLevel(
            level = 9,
            heroRank = "Class S Candidate",
            rankBadgeCode = "S-2",
            district = ZCityDistrict(
                level = 9,
                name = "High-Speed Viaduct",
                zoneCode = "Z-09",
                atmosphere = "Elevated skyline overpass stretching toward the clouds.",
            ),
            tagline = "One step from the summit. Unshakeable aerobic and joint armor.",
            splitSummary = "9×10 or 6×15",
            estimatedMinutes = "65–75 min",
            pushName = "Standard Push-ups",
            pushSub = "6×15 focused sets with 60s recovery",
            pushSets = SetPrescription(sets = 6, repsPerSet = 15, label = "6×15", restSeconds = 60),
            pullName = "Rows or Pull-ups Mix",
            pullSub = "90 inverted rows OR 50 pull-ups + 40 rows",
            pullSets = SetPrescription(sets = 6, repsPerSet = 15, label = "6×15", restSeconds = 60),
            coreName = "Dead Bugs / Hollow Rocks + Planks",
            coreSub = "90 spine-safe reps + 2×60s plank",
            coreSets = SetPrescription(sets = 6, repsPerSet = 15, label = "6×15", restSeconds = 55),
            coreBonusHold = "+ 2×60s Plank",
            legsName = "Bodyweight Squats",
            legsSub = "6×15 full-range squats",
            legsSets = SetPrescription(sets = 6, repsPerSet = 15, label = "6×15", restSeconds = 60),
            cardioName = "Long Aerobic Run",
            cardioSub = "9.0 km Zone-2 run (splittable 4.5 km + 4.5 km)",
            cardioKm = 9.0,
            cardioSets = 2,
        ),
        buildLevel(
            level = 10,
            heroRank = "Class S Limit Breaker",
            rankBadgeCode = "S-1",
            district = ZCityDistrict(
                level = 10,
                name = "Sky Limit Summit",
                zoneCode = "Z-10",
                atmosphere = "Above all of Z-City. Pure, balanced mastery — zero limits.",
            ),
            tagline = "The full balanced Saitama protocol: 100 Push, 100 Pull, 100 Core, 100 Squats, 10K.",
            splitSummary = "10×10 or 5×20",
            estimatedMinutes = "75–90 min",
            pushName = "Standard Push-ups",
            pushSub = "100 crisp push-ups — 5×20 or 10×10",
            pushSets = SetPrescription(sets = 5, repsPerSet = 20, label = "5×20", restSeconds = 60),
            pullName = "Rows or Pull-ups (S-Rank)",
            pullSub = "100 rows OR 50 pull-ups + 50 rows (S-Rank: 100 pull-ups)",
            pullSets = SetPrescription(sets = 10, repsPerSet = 10, label = "10×10", restSeconds = 60),
            coreName = "Spine-Safe Core Mastery",
            coreSub = "100 Dead Bugs / Hollow Rocks / McGill Curl-ups",
            coreSets = SetPrescription(sets = 5, repsPerSet = 20, label = "5×20", restSeconds = 55),
            coreBonusHold = null,
            legsName = "Bodyweight Squats",
            legsSub = "100 strong squats — 5×20",
            legsSets = SetPrescription(sets = 5, repsPerSet = 20, label = "5×20", restSeconds = 60),
            cardioName = "10K Aerobic Run",
            cardioSub = "10.0 km aerobic run (may split 5 km AM + 5 km PM)",
            cardioKm = 10.0,
            cardioSets = 2,
        ),
    )

    fun level(number: Int): WorkoutLevel {
        val clamped = number.coerceIn(MIN_LEVEL, MAX_LEVEL)
        return levels[clamped - 1]
    }

    private fun buildLevel(
        level: Int,
        heroRank: String,
        rankBadgeCode: String,
        district: ZCityDistrict,
        tagline: String,
        splitSummary: String,
        estimatedMinutes: String,
        pushName: String,
        pushSub: String,
        pushSets: SetPrescription,
        pullName: String,
        pullSub: String,
        pullSets: SetPrescription,
        coreName: String,
        coreSub: String,
        coreSets: SetPrescription,
        coreBonusHold: String?,
        legsName: String,
        legsSub: String,
        legsSets: SetPrescription,
        cardioName: String,
        cardioSub: String,
        cardioKm: Double,
        cardioSets: Int,
    ): WorkoutLevel {
        val pushTotal = pushSets.sets * pushSets.repsPerSet
        val pullTotal = pullSets.sets * pullSets.repsPerSet
        val coreTotal = coreSets.sets * coreSets.repsPerSet
        val legsTotal = legsSets.sets * legsSets.repsPerSet
        val indoorMins = (cardioKm * 5.0).toInt().coerceAtLeast(5)
        val cardioLabel = if (cardioSets == 2) {
            "1 session or 2× split"
        } else {
            "1 session"
        }

        return WorkoutLevel(
            level = level,
            heroRank = heroRank,
            rankBadgeCode = rankBadgeCode,
            district = district,
            tagline = tagline,
            recommendedSplitSummary = splitSummary,
            estimatedMinutes = estimatedMinutes,
            push = ExercisePrescription(
                pillar = PillarType.PUSH,
                primaryName = pushName,
                primarySubtitle = pushSub,
                targetReps = pushTotal,
                setPrescription = pushSets,
            ),
            pull = ExercisePrescription(
                pillar = PillarType.PULL,
                primaryName = pullName,
                primarySubtitle = pullSub,
                targetReps = pullTotal,
                setPrescription = pullSets,
                swapLabel = "No-bar swap",
                swapName = "Doorway Towel Rows / Prone Y-T-W",
                swapSubtitle = "Loop a towel on a solid door or do floor Superman pulls (2s squeeze)",
            ),
            core = ExercisePrescription(
                pillar = PillarType.CORE,
                primaryName = coreName,
                primarySubtitle = coreSub,
                targetReps = coreTotal,
                setPrescription = coreSets,
                swapLabel = "Classic sit-ups",
                swapName = "Classic Sit-ups (Purist Mode)",
                swapSubtitle = "$coreTotal controlled reps — keep neck relaxed and neutral",
                swapSafetyTip = CLASSIC_SITUPS_TIP,
                bonusHoldLabel = coreBonusHold,
            ),
            legs = ExercisePrescription(
                pillar = PillarType.LEGS,
                primaryName = legsName,
                primarySubtitle = legsSub,
                targetReps = legsTotal,
                setPrescription = legsSets,
            ),
            cardio = ExercisePrescription(
                pillar = PillarType.CARDIO,
                primaryName = cardioName,
                primarySubtitle = cardioSub,
                targetReps = (cardioKm * 10.0).toInt(),
                setPrescription = SetPrescription(
                    sets = cardioSets,
                    repsPerSet = 1,
                    label = cardioLabel,
                    restSeconds = 0,
                ),
                swapLabel = "Indoor swap",
                swapName = "Indoor Low-Impact Cardio ($indoorMins min)",
                swapSubtitle = "High knees / march intervals, jumping jacks, cycling, or rowing",
                distanceKm = cardioKm,
                indoorMinutes = indoorMins,
            ),
        )
    }
}
