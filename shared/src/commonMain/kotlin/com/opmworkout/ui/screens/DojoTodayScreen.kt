package com.opmworkout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.CalendarDayEntry
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.DayStatus
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.WorkoutCatalog
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.scene_pocket_dojo
import com.opmworkout.shared.resources.scene_rest_dojo
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.ChevronRightIcon
import com.opmworkout.ui.components.FlameIcon
import com.opmworkout.ui.components.OpmButtonVariant
import com.opmworkout.ui.components.OpmCoPilotCard
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmSceneWindow
import com.opmworkout.ui.components.OpmTactileButton
import com.opmworkout.ui.components.PadlockIcon
import com.opmworkout.ui.components.PillarVectorIcon
import com.opmworkout.ui.components.SparkleStarIcon
import com.opmworkout.ui.components.TeaCupIcon
import com.opmworkout.ui.components.TrophyIcon
import com.opmworkout.ui.theme.OpmTheme
import com.opmworkout.ui.theme.pillarAccent
import com.opmworkout.ui.theme.pillarIconOnAccent

@Composable
fun DojoTodayScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
    onNavigateToZCity: () -> Unit = {},
    onOpenRestOathSheet: () -> Unit = {},
    onOpenStreakSheet: () -> Unit = {},
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val level = state.currentLevelSpec
    val isRestDay = state.streak.isTodayRestDay
    val isTodayFullyDone = state.todayLog?.isFullTrainingCompletion == true
    val activeSession = state.activeSession

    val completedPillarsCount = when {
        isTodayFullyDone -> PillarType.ordered.size
        activeSession != null -> activeSession.completedPillarCount(level)
        else -> 0
    }

    val restDaysCompact = state.restDaySchedule.sortedRestDays
        .joinToString("·") { it.singleLetter }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Top Status Bar: Interactive Level & District + Rest Oath + Streak Flame Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    OpmPillBadge(
                        text = "LVL ${level.level} · ${level.district.name.uppercase()}",
                        backgroundColor = colors.heroGold,
                        contentColor = colors.heroGoldInk,
                        borderColor = colors.borderInk,
                        trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 12.dp) },
                        contentDescription = "Level ${level.level} ${level.district.name}. Open Z-City Map",
                        onClick = {
                            store.triggerLightTick()
                            onNavigateToZCity()
                        },
                    )
                }

                OpmPillBadge(
                    text = restDaysCompact,
                    backgroundColor = colors.zCitySkyTint,
                    contentColor = colors.skyOnTint,
                    borderColor = colors.zCitySky.copy(alpha = 0.7f),
                    leadingIcon = { tint -> PadlockIcon(tint = tint, size = 13.dp) },
                    contentDescription = "Locked rest days. Open Rest Day Oath details",
                    onClick = {
                        store.triggerLightTick()
                        onOpenRestOathSheet()
                    },
                )

                OpmPillBadge(
                    text = "${state.streak.currentStreak}",
                    backgroundColor = colors.streakRedTint,
                    contentColor = colors.redOnTint,
                    borderColor = colors.streakRed.copy(alpha = 0.7f),
                    leadingIcon = { tint ->
                        FlameIcon(tint = tint, size = 15.dp, innerTint = colors.heroGold)
                    },
                    contentDescription = "${state.streak.currentStreak} day streak. Open Streak details",
                    onClick = {
                        store.triggerLightTick()
                        onOpenStreakSheet()
                    },
                )
            }
        }

        // 2. Pocket Dojo Living Window OR Cozy Rest Day Tea Sanctuary Window
        if (isRestDay) {
            item {
                CozyRestSanctuaryHero(state = state)
            }
        } else {
            item {
                OpmSceneWindow(
                    drawable = Res.drawable.scene_pocket_dojo,
                    contentDescription = "Sunlit Pocket Dojo training base",
                    height = 210.dp,
                    cornerRadius = 24.dp,
                    borderWidth = 2.5.dp,
                    borderColor = colors.borderInk,
                ) {
                    // Earned Milestones count tag (top-right, read-only calm overlay)
                    OpmPillBadge(
                        text = "${state.unlockedMilestones.size}/${state.allMilestones.size}",
                        backgroundColor = colors.sceneOverlayDark,
                        contentColor = colors.heroGold,
                        leadingIcon = { tint -> TrophyIcon(tint = tint, size = 14.dp) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    )

                    // Floating Quest Progress status tag (bottom-left, read-only calm overlay)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OpmPillBadge(
                            text = if (isTodayFullyDone) {
                                "QUEST COMPLETE · 5/5"
                            } else {
                                "TODAY'S QUEST · $completedPillarsCount/5"
                            },
                            backgroundColor = if (isTodayFullyDone) colors.matchaMint else colors.sceneOverlayDark,
                            contentColor = Color(0xFFFFFFFF),
                            leadingIcon = { tint ->
                                if (isTodayFullyDone) {
                                    CheckmarkIcon(tint = tint, size = 14.dp)
                                } else {
                                    SparkleStarIcon(tint = colors.heroGold, size = 14.dp)
                                }
                            },
                        )
                    }
                }
            }
        }

        // 3. Compact 7-Day Weekly Rhythm Strip
        item {
            WeeklyRhythmStrip(entries = state.streak.weeklyStrip)
        }

        // 4. Co-Pilot Level Suggestion Card (if active & not rest day or anytime)
        state.coPilotRecommendation?.let { rec ->
            item {
                OpmCoPilotCard(
                    recommendation = rec,
                    onAccept = { store.acceptCoPilotLevelChange() },
                    onStay = { store.snoozeCoPilotRecommendation() },
                )
            }
        }

        // 5. Branch: Cozy Rest Day Recovery Checklist vs. 5-Pillar Daily Training List
        if (isRestDay) {
            item {
                Text(
                    text = "Optional Active Recovery",
                    style = typography.title,
                    color = colors.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "100% optional bonus — your streak is already protected today.",
                    style = typography.body,
                    color = colors.inkMuted,
                )
            }

            val checkedIds = state.todayLog?.restRecoveryCheckedIds ?: emptySet()
            items(WorkoutCatalog.activeRecoveryChecklist, key = { it.id }) { item ->
                val checked = item.id in checkedIds
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (checked) colors.matchaMintTint else colors.surface,
                    borderColor = if (checked) colors.matchaMint else colors.borderSoft,
                    borderWidth = if (checked) 2.dp else 1.5.dp,
                    onClick = { store.toggleRestRecoveryItem(item.id) },
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (checked) colors.matchaMint else colors.surfaceTint)
                                .border(
                                    1.5.dp,
                                    if (checked) colors.matchaMintLip else colors.borderSoft,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) {
                                CheckmarkIcon(tint = colors.onAccentWhite, size = 18.dp)
                            } else {
                                TeaCupIcon(tint = colors.mintOnTint, size = 18.dp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, style = typography.subtitle, color = colors.ink)
                            Spacer(Modifier.height(2.dp))
                            Text(text = item.subtitle, style = typography.body, color = colors.inkMuted)
                        }
                        OpmPillBadge(
                            text = item.durationLabel,
                            backgroundColor = colors.surfaceTint,
                            contentColor = colors.inkMuted,
                        )
                    }
                }
            }

            // Next Training Day Preview Card
            item {
                NextTrainingDayPreviewCard(state = state)
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Today's 5 Pillars",
                            style = typography.title,
                            color = colors.ink,
                        )
                        Text(
                            text = "${level.heroRank} · ${level.estimatedMinutes}",
                            style = typography.label,
                            color = colors.inkMuted,
                        )
                    }
                    OpmPillBadge(
                        text = "$completedPillarsCount / 5 DONE",
                        backgroundColor = if (isTodayFullyDone) colors.matchaMintTint else colors.surfaceTint,
                        contentColor = if (isTodayFullyDone) colors.mintOnTint else colors.inkMuted,
                    )
                }
            }

            items(PillarType.ordered, key = { it.id }) { pillar ->
                PillarChecklistRow(
                    pillar = pillar,
                    state = state,
                    onClick = { store.startOrResumeWorkout(pillar) },
                )
            }

            // Primary Hero Gold CTA (or Matcha Mint when complete)
            item {
                Spacer(Modifier.height(4.dp))
                val nextIncompletePillar = if (activeSession != null) {
                    PillarType.ordered.firstOrNull { !activeSession.isPillarComplete(it, level) }
                        ?: PillarType.PUSH
                } else {
                    PillarType.PUSH
                }
                val hasPartialProgress = activeSession != null && activeSession.completedSetCount(level) > 0

                val buttonText = when {
                    isTodayFullyDone -> "TRAINING COMPLETE!"
                    hasPartialProgress -> "CONTINUE TRAINING"
                    else -> "START TRAINING"
                }

                OpmTactileButton(
                    text = buttonText,
                    onClick = { store.startOrResumeWorkout(nextIncompletePillar) },
                    variant = if (isTodayFullyDone) OpmButtonVariant.COMPLETE else OpmButtonVariant.PRIMARY,
                    leadingIcon = if (isTodayFullyDone) {
                        { tint -> CheckmarkIcon(tint = tint, size = 20.dp) }
                    } else null,
                    trailingIcon = if (!isTodayFullyDone) {
                        { tint -> ChevronRightIcon(tint = tint, size = 20.dp) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CozyRestSanctuaryHero(state: OpmUiState) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OpmSceneWindow(
            drawable = Res.drawable.scene_rest_dojo,
            contentDescription = "Hero resting with warm green tea in the Pocket Dojo",
            height = 210.dp,
            cornerRadius = 24.dp,
            borderWidth = 2.5.dp,
            borderColor = colors.matchaMint,
        ) {
            OpmPillBadge(
                text = "LOCKED REST DAY",
                backgroundColor = colors.matchaMint,
                contentColor = colors.onAccentWhite,
                leadingIcon = { tint -> PadlockIcon(tint = tint, size = 13.dp) },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
            )

            OpmPillBadge(
                text = "STREAK PROTECTED",
                backgroundColor = colors.sceneOverlayDark,
                contentColor = colors.matchaMint,
                leadingIcon = { tint -> CheckmarkIcon(tint = tint, size = 13.dp) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            )
        }

        OpmFlatCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.matchaMintTint,
            borderColor = colors.matchaMint,
            borderWidth = 2.dp,
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.matchaMint),
                    contentAlignment = Alignment.Center,
                ) {
                    TeaCupIcon(tint = colors.onAccentWhite, size = 24.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Locked Rest Day · Muscles Grow Today!",
                        style = typography.title,
                        color = colors.ink,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (state.streak.currentStreak > 0) {
                            "Your ${state.streak.currentStreak}-day streak stays warm and protected automatically. Enjoy the tea!"
                        } else {
                            "Recovery days are locked in by design so your joints stay fresh for training days."
                        },
                        style = typography.body,
                        color = colors.inkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun NextTrainingDayPreviewCard(state: OpmUiState) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val level = state.currentLevelSpec

    val nextTrainingDay = (1..7)
        .map { offset -> DayOfWeek.fromEpochDay(state.todayEpochDay + offset) }
        .firstOrNull { !state.restDaySchedule.isRestDay(it) }
        ?: DayOfWeek.MONDAY

    OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.heroGoldTint)
                    .border(1.5.dp, colors.borderInk, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "L${level.level}",
                    style = typography.monoTitle,
                    color = colors.ink,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Training Day · ${nextTrainingDay.fullName}",
                    style = typography.subtitle,
                    color = colors.ink,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${level.district.name} · ${level.push.targetReps} reps/pillar · ${level.cardio.formatDistance(state.preferences.useMiles)}",
                    style = typography.body,
                    color = colors.inkMuted,
                )
            }
        }
    }
}

@Composable
private fun WeeklyRhythmStrip(entries: List<CalendarDayEntry>) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            entries.forEach { entry ->
                val (bg, border, fg) = when (entry.status) {
                    DayStatus.COMPLETED -> Triple(colors.matchaMint, colors.matchaMintLip, colors.onAccentWhite)
                    DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                        Triple(colors.zCitySkyTint, colors.zCitySky, colors.skyOnTint)
                    DayStatus.TODAY_PENDING -> Triple(colors.heroGold, colors.borderInk, colors.heroGoldInk)
                    DayStatus.MISSED -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                    DayStatus.UPCOMING -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(
                            width = if (entry.status == DayStatus.TODAY_PENDING) 2.dp else 1.dp,
                            color = border,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = entry.dayOfWeek.singleLetter,
                        style = typography.monoPill,
                        color = fg,
                    )
                    Box(
                        modifier = Modifier.size(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (entry.status) {
                            DayStatus.COMPLETED -> CheckmarkIcon(tint = fg, size = 14.dp)
                            DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                PadlockIcon(tint = fg, size = 13.dp)
                            DayStatus.TODAY_PENDING -> Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.heroGoldInk),
                            )
                            DayStatus.MISSED -> Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(colors.streakRed.copy(alpha = 0.55f)),
                            )
                            DayStatus.UPCOMING -> Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.borderSoft),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarChecklistRow(
    pillar: PillarType,
    state: OpmUiState,
    onClick: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val level = state.currentLevelSpec
    val exercise = level.exerciseFor(pillar)
    val activeSession = state.activeSession
    val isTodayFullyDone = state.todayLog?.isFullTrainingCompletion == true

    val useNoEquipPull = activeSession?.sessionUseNoEquipmentPull ?: state.preferences.useNoEquipmentPull
    val useClassicCore = activeSession?.sessionUseClassicSitUps ?: !state.preferences.useSpineSafeCore
    val useIndoorCardio = activeSession?.sessionUseIndoorCardio ?: state.preferences.useIndoorCardio

    val isSwapped = when (pillar) {
        PillarType.PULL -> useNoEquipPull && exercise.swapName != null
        PillarType.CORE -> useClassicCore && exercise.swapName != null
        PillarType.CARDIO -> useIndoorCardio && exercise.swapName != null
        else -> false
    }

    val effectiveTitle = if (isSwapped) exercise.swapName ?: exercise.primaryName else exercise.primaryName
    val volumeSummary = when (pillar) {
        PillarType.CARDIO -> if (isSwapped) {
            "${exercise.indoorMinutes ?: 15} min · Low-impact indoor"
        } else {
            "${exercise.formatDistance(state.preferences.useMiles)} · ${exercise.setPrescription.label}"
        }
        else -> buildString {
            append("${exercise.targetReps} reps · ${exercise.setPrescription.label}")
            if (!isSwapped && !exercise.bonusHoldLabel.isNullOrBlank()) {
                append(" ${exercise.bonusHoldLabel}")
            }
        }
    }

    val completedSets = activeSession?.completedSetsFor(pillar) ?: 0
    val totalSets = exercise.setPrescription.sets.coerceAtLeast(1)
    val isDone = isTodayFullyDone || (activeSession?.isPillarComplete(pillar, level) == true)

    val badgeBg = if (isDone) colors.matchaMint else colors.pillarAccent(pillar)
    val badgeIconTint = if (isDone) colors.onAccentWhite else colors.pillarIconOnAccent(pillar)

    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = if (isDone) colors.matchaMintTint else colors.surface,
        borderColor = if (isDone) colors.matchaMint else colors.borderSoft,
        borderWidth = if (isDone) 2.dp else 1.5.dp,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Flat colored vector badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBg)
                    .border(1.5.dp, colors.borderInk.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                PillarVectorIcon(pillar = pillar, tint = badgeIconTint, size = 22.dp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = pillar.shortCode,
                        style = typography.monoPill,
                        color = if (isDone) colors.mintOnTint else colors.inkMuted,
                    )
                    if (isSwapped) {
                        Text(
                            text = "· SWAPPED",
                            style = typography.monoPill,
                            color = colors.skyOnTint,
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = effectiveTitle,
                    style = typography.subtitle,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = volumeSummary,
                    style = typography.body,
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Completion Check Circle / Partial Set Counter
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isDone -> colors.matchaMint
                            completedSets > 0 -> colors.heroGoldTint
                            else -> colors.surfaceTint
                        },
                    )
                    .border(
                        width = 1.5.dp,
                        color = when {
                            isDone -> colors.matchaMintLip
                            completedSets > 0 -> colors.borderInk
                            else -> colors.borderSoft
                        },
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isDone -> CheckmarkIcon(tint = colors.onAccentWhite, size = 18.dp)
                    completedSets > 0 -> Text(
                        text = "$completedSets/$totalSets",
                        style = typography.monoPill,
                        color = colors.ink,
                    )
                    else -> ChevronRightIcon(tint = colors.inkMuted, size = 16.dp)
                }
            }
        }
    }
}
