package com.opmworkout.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.ActiveWorkoutSession
import com.opmworkout.domain.PillarType
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.mascot_hero_pop
import com.opmworkout.shared.resources.scene_zcity_riverside
import com.opmworkout.ui.components.BackArrowIcon
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.ChevronRightIcon
import com.opmworkout.ui.components.OpmButtonVariant
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmSceneWindow
import com.opmworkout.ui.components.OpmTactileButton
import com.opmworkout.ui.components.PillarVectorIcon
import com.opmworkout.ui.components.PlusIcon
import com.opmworkout.ui.components.SkipIcon
import com.opmworkout.ui.components.SparkleStarIcon
import com.opmworkout.ui.components.SwapArrowsIcon
import com.opmworkout.ui.components.TimerClockIcon
import com.opmworkout.ui.theme.OpmTheme
import com.opmworkout.ui.theme.pillarTint
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveWorkoutScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val level = state.currentLevelSpec
    val session = state.activeSession ?: ActiveWorkoutSession(
        epochDay = state.todayEpochDay,
        level = level.level,
    )

    // Live 1-second Rest Timer countdown loop
    LaunchedEffect(session.isRestTimerRunning) {
        while (session.isRestTimerRunning) {
            delay(1_000L)
            store.tickRestTimer()
        }
    }

    val selectedPillar = session.selectedPillar
    val exercise = level.exerciseFor(selectedPillar)
    val completedSets = session.completedSetsFor(selectedPillar)
    val totalSets = session.totalSetsFor(selectedPillar, level)
    val isPillarDone = session.isPillarComplete(selectedPillar, level)
    val isAllDone = session.isAllComplete(level)
    val overallProgress = session.progressFraction(level)

    val isSwapped = when (selectedPillar) {
        PillarType.PULL -> session.sessionUseNoEquipmentPull && exercise.swapName != null
        PillarType.CORE -> session.sessionUseClassicSitUps && exercise.swapName != null
        PillarType.CARDIO -> session.sessionUseIndoorCardio && exercise.swapName != null
        else -> false
    }
    val effectiveName = if (isSwapped) exercise.swapName ?: exercise.primaryName else exercise.primaryName
    val effectiveSub = if (isSwapped) exercise.swapSubtitle ?: exercise.primarySubtitle else exercise.primarySubtitle

    val swapChipText = when (selectedPillar) {
        PillarType.PULL -> if (session.sessionUseNoEquipmentPull) "Using Towel Rows · Switch to Bar" else "Swap: Towel Rows (No Bar)"
        PillarType.CORE -> if (session.sessionUseClassicSitUps) "Classic Sit-ups · Switch to Spine-Safe" else "Swap: Classic Sit-ups"
        PillarType.CARDIO -> if (session.sessionUseIndoorCardio) "Indoor Swap · Switch to Outdoor Run" else "Swap: Indoor Cardio"
        else -> null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // 1. Focused Top Bar + Overall Progress Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.borderSoft, CircleShape)
                        .semantics {
                            contentDescription = "Back to Pocket Dojo"
                            role = Role.Button
                        }
                        .clickable { store.closeActiveSession() },
                    contentAlignment = Alignment.Center,
                ) {
                    BackArrowIcon(tint = colors.ink, size = 20.dp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Level ${level.level} · ${level.district.name}",
                        style = typography.subtitle,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${session.completedPillarCount(level)}/5 pillars · ${session.completedSetCount(level)}/${session.totalSetCount(level)} sets",
                        style = typography.monoPill,
                        color = colors.inkMuted,
                    )
                }

                OpmPillBadge(
                    text = "${(overallProgress * 100).toInt()}%",
                    backgroundColor = if (isAllDone) colors.matchaMint else colors.heroGold,
                    contentColor = if (isAllDone) colors.onAccentWhite else colors.heroGoldInk,
                    borderColor = colors.borderInk,
                )
            }

            // Overall flat progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surfaceTint)
                    .border(1.5.dp, colors.borderSoft, RoundedCornerShape(999.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(overallProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (isAllDone) colors.matchaMint else colors.heroGold),
                )
            }
        }

        // 2. Horizontal 5-Pillar Pill Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PillarType.ordered.forEach { pillar ->
                val isSelected = pillar == selectedPillar
                val done = session.isPillarComplete(pillar, level)
                val pillShape = RoundedCornerShape(999.dp)
                val bg = when {
                    isSelected -> colors.heroGold
                    done -> colors.matchaMintTint
                    else -> colors.surface
                }
                val fg = when {
                    isSelected -> colors.heroGoldInk
                    done -> colors.mintOnTint
                    else -> colors.inkMuted
                }
                val borderCol = when {
                    isSelected -> colors.borderInk
                    done -> colors.matchaMint
                    else -> colors.borderSoft
                }

                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(pillShape)
                        .background(bg)
                        .border(if (isSelected) 2.dp else 1.5.dp, borderCol, pillShape)
                        .semantics {
                            this.selected = isSelected
                            this.role = Role.Tab
                            this.contentDescription = "${pillar.displayName} pillar"
                        }
                        .clickable { store.selectPillar(pillar) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (done) {
                        CheckmarkIcon(tint = if (isSelected) colors.heroGoldInk else colors.matchaMint, size = 14.dp)
                    } else {
                        PillarVectorIcon(pillar = pillar, tint = fg, size = 15.dp)
                    }
                    Text(
                        text = pillar.shortCode,
                        style = typography.monoPill,
                        color = fg,
                    )
                }
            }
        }

        // 3. Scrollable Exercise Core Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Contextual Mini Scene Strip: Outdoor Z-City Riverside on RUN, Mascot/Dojo on Strength
            if (selectedPillar == PillarType.CARDIO) {
                OpmSceneWindow(
                    drawable = Res.drawable.scene_zcity_riverside,
                    contentDescription = "Z-City Riverside running track",
                    height = 112.dp,
                    cornerRadius = 20.dp,
                    borderWidth = 2.dp,
                ) {
                    OpmPillBadge(
                        text = if (session.sessionUseIndoorCardio) "INDOOR CARDIO MODE" else "Z-CITY OUTDOOR RUN",
                        backgroundColor = colors.sceneOverlayDark,
                        contentColor = colors.zCitySky,
                        borderColor = colors.zCitySky,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp),
                    )
                }
            } else {
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.pillarTint(selectedPillar),
                    borderColor = colors.borderInk,
                    borderWidth = 2.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.mascot_hero_pop),
                            contentDescription = "Dojo Hero cheering",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, colors.borderInk, RoundedCornerShape(14.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedPillar.displayName.uppercase()} PILLAR · DOJO FOCUS",
                                style = typography.monoPill,
                                color = colors.inkMuted,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = effectiveSub,
                                style = typography.bodyBold,
                                color = colors.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Exercise Title + 1-Tap Swap Pill
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = effectiveName,
                    style = typography.headline,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                )

                if (selectedPillar == PillarType.CARDIO) {
                    Text(
                        text = effectiveSub,
                        style = typography.body,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center,
                    )
                }

                if (swapChipText != null) {
                    val swapShape = RoundedCornerShape(999.dp)
                    Row(
                        modifier = Modifier
                            .clip(swapShape)
                            .background(colors.zCitySkyTint)
                            .border(1.5.dp, colors.zCitySky, swapShape)
                            .semantics { role = Role.Button }
                            .clickable {
                                when (selectedPillar) {
                                    PillarType.PULL -> store.toggleSessionPullSwap()
                                    PillarType.CORE -> store.toggleSessionCoreSwap()
                                    PillarType.CARDIO -> store.toggleSessionCardioSwap()
                                    else -> Unit
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SwapArrowsIcon(tint = colors.skyOnTint, size = 16.dp)
                        Text(
                            text = swapChipText,
                            style = typography.label,
                            color = colors.skyOnTint,
                        )
                    }
                }
            }

            // Giant Tabular Rep / Distance Hero Counter
            OpmFlatCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = if (isPillarDone) colors.matchaMintTint else colors.surface,
                borderColor = if (isPillarDone) colors.matchaMint else colors.borderInk,
                borderWidth = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val bigNumber = when (selectedPillar) {
                        PillarType.CARDIO -> if (session.sessionUseIndoorCardio) {
                            "${exercise.indoorMinutes ?: 15} min"
                        } else {
                            exercise.formatDistance(state.preferences.useMiles)
                        }
                        else -> "${exercise.setPrescription.repsPerSet}"
                    }

                    val counterCaption = when (selectedPillar) {
                        PillarType.CARDIO -> if (isPillarDone) "Cardio goal completed!" else exercise.setPrescription.label
                        else -> if (isPillarDone) {
                            "All $totalSets sets done · ${exercise.targetReps} total reps!"
                        } else {
                            "reps this set · Set ${(completedSets + 1).coerceAtMost(totalSets)} of $totalSets · ${exercise.targetReps} total"
                        }
                    }

                    Text(
                        text = bigNumber,
                        style = typography.monoHero,
                        color = if (isPillarDone) colors.mintOnTint else colors.ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = counterCaption,
                        style = typography.bodyBold,
                        color = colors.inkMuted,
                        textAlign = TextAlign.Center,
                    )

                    if (!isSwapped && !exercise.bonusHoldLabel.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        OpmPillBadge(
                            text = "BONUS ${exercise.bonusHoldLabel}",
                            backgroundColor = colors.matchaMintTint,
                            contentColor = colors.mintOnTint,
                            borderColor = colors.matchaMint,
                        )
                    }
                }
            }

            // Interactive Set Breakdown Chips
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "TAP A SET TO CHECK OFF",
                    style = typography.monoPill,
                    color = colors.inkMuted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(totalSets) { index ->
                        val setDone = index < completedSets
                        val isNext = index == completedSets && !isPillarDone
                        val chipLabel = if (selectedPillar == PillarType.CARDIO) {
                            if (totalSets == 1) "Complete Session" else "Split ${index + 1}"
                        } else {
                            "Set ${index + 1} · ${exercise.setPrescription.repsPerSet}"
                        }
                        val chipShape = RoundedCornerShape(14.dp)
                        val chipBg = when {
                            setDone -> colors.matchaMint
                            isNext -> colors.heroGold
                            else -> colors.surfaceTint
                        }
                        val chipFg = when {
                            setDone -> colors.onAccentWhite
                            isNext -> colors.heroGoldInk
                            else -> colors.inkMuted
                        }
                        val chipBorder = when {
                            setDone -> colors.matchaMintLip
                            isNext -> colors.borderInk
                            else -> colors.borderSoft
                        }

                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(chipShape)
                                .background(chipBg)
                                .border(if (isNext) 2.dp else 1.5.dp, chipBorder, chipShape)
                                .semantics {
                                    role = Role.Checkbox
                                    selected = setDone
                                }
                                .clickable { store.toggleSetChip(selectedPillar, index) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (setDone) {
                                CheckmarkIcon(tint = chipFg, size = 15.dp)
                            }
                            Text(
                                text = chipLabel,
                                style = typography.monoPill,
                                color = chipFg,
                            )
                        }
                    }
                }
            }

            // Live Rest Timer Card (or quick start button when idle on strength sets)
            if (session.isRestTimerRunning || session.restTimerRemainingSeconds > 0) {
                RestTimerCard(
                    remainingSeconds = session.restTimerRemainingSeconds,
                    totalSeconds = session.restTimerTotalSeconds.coerceAtLeast(1),
                    onAddFifteen = { store.addRestSeconds(15) },
                    onSkip = { store.skipRestTimer() },
                )
            } else if (exercise.setPrescription.restSeconds > 0 && !isPillarDone) {
                val quickShape = RoundedCornerShape(999.dp)
                Row(
                    modifier = Modifier
                        .clip(quickShape)
                        .background(colors.surfaceTint)
                        .border(1.5.dp, colors.borderSoft, quickShape)
                        .clickable { store.startRestTimer(exercise.setPrescription.restSeconds) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    TimerClockIcon(tint = colors.inkMuted, size = 16.dp)
                    Text(
                        text = "Start ${exercise.setPrescription.restSeconds}s Rest Timer",
                        style = typography.label,
                        color = colors.inkMuted,
                    )
                }
            }
        }

        // 4. Bottom Sticky Action Button
        val nextIncomplete = PillarType.ordered.firstOrNull {
            it != selectedPillar && !session.isPillarComplete(it, level)
        }
        val bottomLabel = when {
            isAllDone -> "FINISH WORKOUT!"
            isPillarDone && nextIncomplete != null -> "NEXT: ${nextIncomplete.displayName.uppercase()}"
            selectedPillar == PillarType.CARDIO -> if (totalSets == 1) "COMPLETE CARDIO" else "COMPLETE SPLIT ${completedSets + 1}"
            else -> "COMPLETE SET ${completedSets + 1}"
        }
        val bottomVariant = when {
            isAllDone -> OpmButtonVariant.PRIMARY
            isPillarDone -> OpmButtonVariant.SKY
            else -> OpmButtonVariant.COMPLETE
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .border(width = 1.dp, color = colors.borderSoft)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            OpmTactileButton(
                text = bottomLabel,
                onClick = {
                    when {
                        isAllDone -> store.finishWorkout()
                        isPillarDone && nextIncomplete != null -> store.selectPillar(nextIncomplete)
                        else -> {
                            val willFinishCurrentPillar = (completedSets + 1) >= totalSets
                            store.completeNextSet(selectedPillar)
                            if (willFinishCurrentPillar && nextIncomplete != null) {
                                store.selectPillar(nextIncomplete)
                            }
                        }
                    }
                },
                variant = bottomVariant,
                leadingIcon = { tint ->
                    when {
                        isAllDone -> SparkleStarIcon(tint = tint, size = 20.dp)
                        isPillarDone -> ChevronRightIcon(tint = tint, size = 20.dp)
                        else -> CheckmarkIcon(tint = tint, size = 20.dp)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun RestTimerCard(
    remainingSeconds: Int,
    totalSeconds: Int,
    onAddFifteen: () -> Unit,
    onSkip: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    val fraction = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.zCitySkyTint,
        borderColor = colors.zCitySky,
        borderWidth = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TimerClockIcon(tint = colors.skyOnTint, size = 22.dp)
                    Column {
                        Text(
                            text = "REST TIMER",
                            style = typography.monoPill,
                            color = colors.skyOnTint,
                        )
                        Text(
                            text = formatted,
                            style = typography.monoHeadline,
                            color = colors.ink,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // +15s Pill
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.5.dp, colors.zCitySky, RoundedCornerShape(12.dp))
                            .clickable(onClick = onAddFifteen)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        PlusIcon(tint = colors.ink, size = 14.dp)
                        Text(text = "15s", style = typography.monoPill, color = colors.ink)
                    }

                    // Skip Pill
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.zCitySky)
                            .border(1.5.dp, colors.borderInk, RoundedCornerShape(12.dp))
                            .clickable(onClick = onSkip)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SkipIcon(tint = colors.onAccentWhite, size = 14.dp)
                        Text(text = "Skip", style = typography.label, color = colors.onAccentWhite)
                    }
                }
            }

            // Flat countdown bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.zCitySky.copy(alpha = 0.5f), RoundedCornerShape(999.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.zCitySky),
                )
            }
        }
    }
}
