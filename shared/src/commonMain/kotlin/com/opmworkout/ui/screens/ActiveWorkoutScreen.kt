package com.opmworkout.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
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
import com.opmworkout.ui.theme.OpmMotion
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
    val reduceMotion = OpmTheme.reduceMotion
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
    val progressPct = (overallProgress * 100).toInt()

    val animatedOverallProgress by animateFloatAsState(
        targetValue = overallProgress.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.86f, stiffness = 340f),
        label = "overallWorkoutProgress",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // 1. Focused Top Bar + Smoothly Animated Overall Progress Bar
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
                val backInteraction = remember { MutableInteractionSource() }
                val backPressed by backInteraction.collectIsPressedAsState()
                val backScale by animateFloatAsState(
                    targetValue = if (backPressed) 0.90f else 1f,
                    animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                    label = "activeBackScale",
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                        }
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.borderSoft, CircleShape)
                        .semantics {
                            contentDescription = "Back to Pocket Dojo"
                            role = Role.Button
                        }
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                        ) {
                            store.triggerLightTick()
                            store.closeActiveSession()
                        },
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

                // Animated numeric roll percentage pill
                val pctBg by animateColorAsState(
                    targetValue = if (isAllDone) colors.matchaMint else colors.heroGold,
                    animationSpec = if (reduceMotion) tween(0) else tween(200),
                    label = "pctPillBg",
                )
                val pctFg by animateColorAsState(
                    targetValue = if (isAllDone) colors.onAccentWhite else colors.heroGoldInk,
                    animationSpec = if (reduceMotion) tween(0) else tween(200),
                    label = "pctPillFg",
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(pctBg)
                        .border(1.5.dp, colors.borderInk, RoundedCornerShape(999.dp))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = progressPct,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(80)) togetherWith fadeOut(tween(60))
                            } else {
                                val up = targetState >= initialState
                                (slideInVertically(tween(200)) { if (up) it / 2 else -it / 2 } + fadeIn(tween(180))) togetherWith
                                    (slideOutVertically(tween(160)) { if (up) -it / 2 else it / 2 } + fadeOut(tween(120)))
                            }
                        },
                        label = "pctRoll",
                    ) { pct ->
                        Text(
                            text = "$pct%",
                            style = typography.monoPill,
                            color = pctFg,
                        )
                    }
                }
            }

            // Smoothly Animated Overall Flat Progress Bar
            val barColor by animateColorAsState(
                targetValue = if (isAllDone) colors.matchaMint else colors.heroGold,
                animationSpec = if (reduceMotion) tween(0) else tween(220),
                label = "overallBarColor",
            )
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
                        .fillMaxWidth(animatedOverallProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(barColor),
                )
            }
        }

        // 2. Horizontal 5-Pillar Pill Tabs with smooth color & press-scale transitions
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
                val pillInteraction = remember { MutableInteractionSource() }
                val pillPressed by pillInteraction.collectIsPressedAsState()
                val pillScale by animateFloatAsState(
                    targetValue = if (pillPressed) 0.93f else 1f,
                    animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                    label = "pillarTabScale",
                )
                val bg by animateColorAsState(
                    targetValue = when {
                        isSelected -> colors.heroGold
                        done -> colors.matchaMintTint
                        else -> colors.surface
                    },
                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                    label = "pillarTabBg",
                )
                val fg by animateColorAsState(
                    targetValue = when {
                        isSelected -> colors.heroGoldInk
                        done -> colors.mintOnTint
                        else -> colors.inkMuted
                    },
                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                    label = "pillarTabFg",
                )
                val borderCol by animateColorAsState(
                    targetValue = when {
                        isSelected -> colors.borderInk
                        done -> colors.matchaMint
                        else -> colors.borderSoft
                    },
                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                    label = "pillarTabBorder",
                )

                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .clip(pillShape)
                        .background(bg)
                        .border(if (isSelected) 2.dp else 1.5.dp, borderCol, pillShape)
                        .semantics {
                            this.selected = isSelected
                            this.role = Role.Tab
                            this.contentDescription = "${pillar.displayName} pillar"
                        }
                        .clickable(
                            interactionSource = pillInteraction,
                            indication = null,
                        ) { store.selectPillar(pillar) }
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

        // 3. Scrollable Exercise Core Content with Directional Pillar Slide + Numeric Roll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(
                targetState = selectedPillar,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                    } else {
                        val forward = targetState.ordinal > initialState.ordinal
                        (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { if (forward) it / 4 else -it / 4 } +
                            fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { if (forward) -it / 4 else it / 4 } +
                                fadeOut(tween(140)))
                    }
                },
                label = "activePillarContent",
            ) { pillar ->
                val pillarExercise = level.exerciseFor(pillar)
                val pillarCompletedSets = session.completedSetsFor(pillar)
                val pillarTotalSets = session.totalSetsFor(pillar, level)
                val pillarDone = session.isPillarComplete(pillar, level)

                val isSwapped = when (pillar) {
                    PillarType.PULL -> session.sessionUseNoEquipmentPull && pillarExercise.swapName != null
                    PillarType.CORE -> session.sessionUseClassicSitUps && pillarExercise.swapName != null
                    PillarType.CARDIO -> session.sessionUseIndoorCardio && pillarExercise.swapName != null
                    else -> false
                }
                val effectiveName = if (isSwapped) pillarExercise.swapName ?: pillarExercise.primaryName else pillarExercise.primaryName
                val effectiveSub = if (isSwapped) pillarExercise.swapSubtitle ?: pillarExercise.primarySubtitle else pillarExercise.primarySubtitle

                val swapChipText = when (pillar) {
                    PillarType.PULL -> if (session.sessionUseNoEquipmentPull) "Using Towel Rows · Switch to Bar" else "Swap: Towel Rows (No Bar)"
                    PillarType.CORE -> if (session.sessionUseClassicSitUps) "Classic Sit-ups · Switch to Spine-Safe" else "Swap: Classic Sit-ups"
                    PillarType.CARDIO -> if (session.sessionUseIndoorCardio) "Indoor Swap · Switch to Outdoor Run" else "Swap: Indoor Cardio"
                    else -> null
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Contextual Mini Scene Strip: Outdoor Z-City Riverside on RUN, Mascot/Dojo on Strength
                    if (pillar == PillarType.CARDIO) {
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
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp),
                            )
                        }
                    } else {
                        OpmFlatCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = colors.pillarTint(pillar),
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
                                        text = "${pillar.displayName.uppercase()} PILLAR · DOJO FOCUS",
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
                        AnimatedContent(
                            targetState = effectiveName,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "exerciseTitleSwap",
                        ) { title ->
                            Text(
                                text = title,
                                style = typography.headline,
                                color = colors.ink,
                                textAlign = TextAlign.Center,
                            )
                        }

                        if (pillar == PillarType.CARDIO) {
                            Text(
                                text = effectiveSub,
                                style = typography.body,
                                color = colors.inkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }

                        if (swapChipText != null) {
                            OpmPillBadge(
                                text = swapChipText,
                                backgroundColor = colors.zCitySkyTint,
                                contentColor = colors.skyOnTint,
                                borderColor = colors.zCitySky,
                                textStyle = typography.label,
                                leadingIcon = { tint -> SwapArrowsIcon(tint = tint, size = 16.dp) },
                                onClick = {
                                    when (pillar) {
                                        PillarType.PULL -> store.toggleSessionPullSwap()
                                        PillarType.CORE -> store.toggleSessionCoreSwap()
                                        PillarType.CARDIO -> store.toggleSessionCardioSwap()
                                        else -> Unit
                                    }
                                },
                            )
                        }
                    }

                    // Giant Tabular Rep / Distance Hero Counter with Numeric Roll
                    val cardBg by animateColorAsState(
                        targetValue = if (pillarDone) colors.matchaMintTint else colors.surface,
                        animationSpec = if (reduceMotion) tween(0) else tween(220),
                        label = "heroCounterBg",
                    )
                    val cardBorder by animateColorAsState(
                        targetValue = if (pillarDone) colors.matchaMint else colors.borderInk,
                        animationSpec = if (reduceMotion) tween(0) else tween(220),
                        label = "heroCounterBorder",
                    )

                    OpmFlatCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
                            ),
                        backgroundColor = cardBg,
                        borderColor = cardBorder,
                        borderWidth = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            val bigNumber = when (pillar) {
                                PillarType.CARDIO -> if (session.sessionUseIndoorCardio) {
                                    "${pillarExercise.indoorMinutes ?: 15} min"
                                } else {
                                    pillarExercise.formatDistance(state.preferences.useMiles)
                                }
                                else -> "${pillarExercise.setPrescription.repsPerSet}"
                            }

                            val counterCaption = when (pillar) {
                                PillarType.CARDIO -> if (pillarDone) "Cardio goal completed!" else pillarExercise.setPrescription.label
                                else -> if (pillarDone) {
                                    "All $pillarTotalSets sets done · ${pillarExercise.targetReps} total reps!"
                                } else {
                                    "reps this set · Set ${(pillarCompletedSets + 1).coerceAtMost(pillarTotalSets)} of $pillarTotalSets · ${pillarExercise.targetReps} total"
                                }
                            }

                            AnimatedContent(
                                targetState = Triple(bigNumber, pillarCompletedSets, pillarDone),
                                transitionSpec = {
                                    if (reduceMotion) {
                                        fadeIn(tween(100)) togetherWith fadeOut(tween(80))
                                    } else {
                                        val forward = targetState.second >= initialState.second
                                        (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { if (forward) it / 3 else -it / 3 } +
                                            fadeIn(tween(200))) togetherWith
                                            (slideOutVertically(tween(160, easing = FastOutSlowInEasing)) { if (forward) -it / 3 else it / 3 } +
                                                fadeOut(tween(140)))
                                    }
                                },
                                label = "repCounterRoll",
                            ) { (displayValue, _, doneFlag) ->
                                Text(
                                    text = displayValue,
                                    style = typography.monoHero,
                                    color = if (doneFlag) colors.mintOnTint else colors.ink,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            AnimatedContent(
                                targetState = counterCaption,
                                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                                label = "counterCaptionRoll",
                            ) { caption ->
                                Text(
                                    text = caption,
                                    style = typography.bodyBold,
                                    color = colors.inkMuted,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            if (!isSwapped && !pillarExercise.bonusHoldLabel.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                OpmPillBadge(
                                    text = "BONUS ${pillarExercise.bonusHoldLabel}",
                                    backgroundColor = colors.matchaMintTint,
                                    contentColor = colors.mintOnTint,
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
                            repeat(pillarTotalSets) { index ->
                                val setDone = index < pillarCompletedSets
                                val isNext = index == pillarCompletedSets && !pillarDone
                                val chipLabel = if (pillar == PillarType.CARDIO) {
                                    if (pillarTotalSets == 1) "Complete Session" else "Split ${index + 1}"
                                } else {
                                    "Set ${index + 1} · ${pillarExercise.setPrescription.repsPerSet}"
                                }
                                val chipShape = RoundedCornerShape(14.dp)
                                val chipInteraction = remember { MutableInteractionSource() }
                                val chipPressed by chipInteraction.collectIsPressedAsState()
                                val chipScale by animateFloatAsState(
                                    targetValue = if (chipPressed) 0.92f else 1f,
                                    animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                                    label = "setChipScale",
                                )
                                val chipBg by animateColorAsState(
                                    targetValue = when {
                                        setDone -> colors.matchaMint
                                        isNext -> colors.heroGold
                                        else -> colors.surfaceTint
                                    },
                                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                                    label = "setChipBg",
                                )
                                val chipFg by animateColorAsState(
                                    targetValue = when {
                                        setDone -> colors.onAccentWhite
                                        isNext -> colors.heroGoldInk
                                        else -> colors.inkMuted
                                    },
                                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                                    label = "setChipFg",
                                )
                                val chipBorder by animateColorAsState(
                                    targetValue = when {
                                        setDone -> colors.matchaMintLip
                                        isNext -> colors.borderInk
                                        else -> colors.borderSoft
                                    },
                                    animationSpec = if (reduceMotion) tween(0) else tween(180),
                                    label = "setChipBorder",
                                )

                                Row(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .graphicsLayer {
                                            scaleX = chipScale
                                            scaleY = chipScale
                                        }
                                        .clip(chipShape)
                                        .background(chipBg)
                                        .border(if (isNext) 2.dp else 1.5.dp, chipBorder, chipShape)
                                        .semantics {
                                            role = Role.Checkbox
                                            selected = setDone
                                        }
                                        .clickable(
                                            interactionSource = chipInteraction,
                                            indication = null,
                                        ) { store.toggleSetChip(pillar, index) }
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
                }
            }

            // Live Rest Timer Card (smooth AnimatedVisibility)
            val showRestCard = session.isRestTimerRunning || session.restTimerRemainingSeconds > 0
            AnimatedVisibility(
                visible = showRestCard,
                enter = fadeIn(tween(200)) + expandVertically(),
                exit = fadeOut(tween(160)) + shrinkVertically(),
            ) {
                RestTimerCard(
                    remainingSeconds = session.restTimerRemainingSeconds,
                    totalSeconds = session.restTimerTotalSeconds.coerceAtLeast(1),
                    onAddFifteen = { store.addRestSeconds(15) },
                    onSkip = { store.skipRestTimer() },
                )
            }

            AnimatedVisibility(
                visible = !showRestCard && exercise.setPrescription.restSeconds > 0 && !isPillarDone,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(120)),
            ) {
                OpmPillBadge(
                    text = "Start ${exercise.setPrescription.restSeconds}s Rest Timer",
                    backgroundColor = colors.surfaceTint,
                    contentColor = colors.inkMuted,
                    borderColor = colors.borderSoft,
                    textStyle = typography.label,
                    leadingIcon = { tint -> TimerClockIcon(tint = tint, size = 16.dp) },
                    onClick = { store.startRestTimer(exercise.setPrescription.restSeconds) },
                )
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
    val reduceMotion = OpmTheme.reduceMotion
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    val fraction = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = if (reduceMotion) tween(0) else tween(350, easing = FastOutSlowInEasing),
        label = "restTimerFill",
    )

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
                    OpmPillBadge(
                        text = "15s",
                        backgroundColor = colors.surface,
                        contentColor = colors.ink,
                        borderColor = colors.zCitySky,
                        leadingIcon = { tint -> PlusIcon(tint = tint, size = 14.dp) },
                        onClick = onAddFifteen,
                    )

                    // Skip Pill
                    OpmPillBadge(
                        text = "Skip",
                        backgroundColor = colors.zCitySky,
                        contentColor = colors.onAccentWhite,
                        borderColor = colors.borderInk,
                        textStyle = typography.label,
                        leadingIcon = { tint -> SkipIcon(tint = tint, size = 14.dp) },
                        onClick = onSkip,
                    )
                }
            }

            // Smoothly animated flat countdown bar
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
                        .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.zCitySky),
                )
            }
        }
    }
}
