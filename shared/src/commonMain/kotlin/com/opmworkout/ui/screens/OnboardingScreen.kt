package com.opmworkout.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.RestDaySchedule
import com.opmworkout.domain.WorkoutCatalog
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.domain.formatReminderTime
import com.opmworkout.platform.PlatformBackHandler
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.mascot_hero_pop
import com.opmworkout.ui.components.BackArrowIcon
import com.opmworkout.ui.components.BellIcon
import com.opmworkout.ui.components.ChevronRightIcon
import com.opmworkout.ui.components.DumbbellPushIcon
import com.opmworkout.ui.components.MinusIcon
import com.opmworkout.ui.components.OpmButtonVariant
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmHoldCommitButton
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmTactileButton
import com.opmworkout.ui.components.PadlockIcon
import com.opmworkout.ui.components.PlusIcon
import com.opmworkout.ui.components.ZCityMapIcon
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import org.jetbrains.compose.resources.painterResource

@Composable
fun OnboardingScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    var step by rememberSaveable { mutableIntStateOf(0) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(state.preferences.notificationsEnabled) }
    var reminderMinutesFromMidnight by rememberSaveable {
        mutableIntStateOf(state.preferences.reminderHour * 60 + state.preferences.reminderMinute)
    }

    val reminderHour = (reminderMinutesFromMidnight / 60).coerceIn(0, 23)
    val reminderMinute = (reminderMinutesFromMidnight % 60).coerceIn(0, 59)

    // System Back steps cleanly backward in Step 2 & Step 3 with reverse slide animation!
    PlatformBackHandler(enabled = step > 0) {
        store.triggerLightTick()
        step -= 1
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Compact Top Progress Header (Zero menu chrome)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (step > 0) {
                val backInteraction = remember { MutableInteractionSource() }
                val backPressed by backInteraction.collectIsPressedAsState()
                val backScale by animateFloatAsState(
                    targetValue = if (backPressed) 0.90f else 1f,
                    animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                    label = "onboardingBackScale",
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .graphicsLayer {
                            scaleX = backScale
                            scaleY = backScale
                        }
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.borderSoft, CircleShape)
                        .semantics {
                            contentDescription = "Previous step"
                            role = Role.Button
                        }
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                        ) {
                            store.triggerLightTick()
                            step -= 1
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BackArrowIcon(tint = colors.ink, size = 18.dp)
                }
            } else {
                Spacer(Modifier.size(38.dp))
            }

            // 3-step segmented bar
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(3) { index ->
                    val filled = index <= step
                    val segBg by animateColorAsState(
                        targetValue = if (filled) colors.heroGold else colors.surfaceTint,
                        animationSpec = if (reduceMotion) tween(0) else tween(200),
                        label = "stepSegBg",
                    )
                    val segBorder by animateColorAsState(
                        targetValue = if (filled) colors.borderInk else colors.borderSoft,
                        animationSpec = if (reduceMotion) tween(0) else tween(200),
                        label = "stepSegBorder",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(segBg)
                            .border(
                                width = 1.5.dp,
                                color = segBorder,
                                shape = RoundedCornerShape(999.dp),
                            ),
                    )
                }
            }

            Text(
                text = "${step + 1}/3",
                style = typography.monoPill,
                color = colors.inkMuted,
                modifier = Modifier.width(34.dp),
                textAlign = TextAlign.End,
            )
        }

        // Animated Zero-Scroll Step Content
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                } else {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { if (forward) it / 4 else -it / 4 } +
                        fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { if (forward) -it / 4 else it / 4 } +
                            fadeOut(tween(140)))
                }
            },
            label = "onboardingStep",
        ) { activeStep ->
            when (activeStep) {
                0 -> OnboardingWelcomeStep(
                    onNext = {
                        store.triggerLightTick()
                        step = 1
                    },
                )
                1 -> OnboardingLevelStep(
                    levels = state.allLevels,
                    selectedLevel = state.draftStartLevel,
                    useMiles = state.preferences.useMiles,
                    onSelectLevel = { store.setDraftStartLevel(it) },
                    onNext = {
                        store.triggerLightTick()
                        step = 2
                    },
                )
                else -> OnboardingLockRestDaysStep(
                    draftRestDays = state.draftRestDays,
                    notificationsEnabled = notificationsEnabled,
                    reminderHour = reminderHour,
                    reminderMinute = reminderMinute,
                    onToggleDay = { store.toggleDraftRestDay(it) },
                    onToggleNotifications = {
                        store.triggerLightTick()
                        notificationsEnabled = it
                    },
                    onStepReminder = { deltaMins ->
                        store.triggerLightTick()
                        val total = (reminderMinutesFromMidnight + deltaMins + 1440) % 1440
                        reminderMinutesFromMidnight = total
                    },
                    onHoldTick = { store.triggerLightTick() },
                    onCommitLock = {
                        store.commitOnboardingAndLockRestDays(
                            notificationsEnabled = notificationsEnabled,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                        )
                    },
                )
            }
        }
    }
}

/**
 * Step 1: Welcome — 100% fits viewport height with zero vertical scrolling.
 */
@Composable
private fun OnboardingWelcomeStep(
    onNext: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Proportionally-sized Chibi Mascot Hero Window (adapts cleanly to any phone height)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(min = 128.dp, max = 204.dp)
                    .heightIn(min = 128.dp, max = 204.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.heroGoldTint)
                    .border(2.5.dp, colors.borderInk, RoundedCornerShape(26.dp)),
            ) {
                Image(
                    painter = painterResource(Res.drawable.mascot_hero_pop),
                    contentDescription = "Pocket Dojo Hero Mascot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                OpmPillBadge(
                    text = "POCKET DOJO",
                    backgroundColor = colors.heroGold,
                    contentColor = colors.heroGoldInk,
                    borderColor = colors.borderInk,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Train Like a Hero,\nWithout Burnout",
            style = typography.headline,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Balanced One-Punch Man progression built for real strength, healthy joints, and sustainable streaks.",
            style = typography.body,
            color = colors.inkMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(Modifier.height(14.dp))

        // 3 Tight Compact Highlight Pills
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OnboardingCompactHighlight(
                badgeBg = colors.heroGoldTint,
                icon = { DumbbellPushIcon(tint = colors.ink, size = 18.dp) },
                title = "5 Balanced Pillars",
                subtitle = "Push, Pull, Core, Legs & Run with joint-friendly swaps.",
            )
            OnboardingCompactHighlight(
                badgeBg = colors.zCitySkyTint,
                icon = { ZCityMapIcon(tint = colors.skyOnTint, size = 18.dp) },
                title = "10 Z-City Districts",
                subtitle = "Climb from Apartment Balcony (L1) to Sky Limit Summit (L10).",
            )
            OnboardingCompactHighlight(
                badgeBg = colors.matchaMintTint,
                icon = { PadlockIcon(tint = colors.mintOnTint, size = 18.dp) },
                title = "2 Locked Rest Days",
                subtitle = "Built-in recovery protects your shins, shoulders, and streak.",
            )
        }

        Spacer(Modifier.height(16.dp))

        OpmTactileButton(
            text = "Let's Get Ready",
            onClick = onNext,
            variant = OpmButtonVariant.PRIMARY,
            height = 54.dp,
            trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 18.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun OnboardingCompactHighlight(
    badgeBg: Color,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(badgeBg)
                    .border(1.dp, colors.borderSoft, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = typography.subtitle,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = typography.label,
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Step 2: Interactive Zero-Scroll Starting Level Selector (2x5 L1–L10 Grid + Animated Live District Preview).
 */
@Composable
private fun OnboardingLevelStep(
    levels: List<WorkoutLevel>,
    selectedLevel: Int,
    useMiles: Boolean,
    onSelectLevel: (Int) -> Unit,
    onNext: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    val activeLevel = levels.firstOrNull { it.level == selectedLevel }
        ?: WorkoutCatalog.level(selectedLevel)
    val firstRow = levels.take(5)
    val secondRow = levels.drop(5).take(5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Pick Your Starting District",
                style = typography.headline,
                color = colors.ink,
            )
            Text(
                text = "Start where reps feel crisp. You can change levels anytime.",
                style = typography.body,
                color = colors.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Crisp 2-Row L1–L10 Tactile Selector Grid (5 per row)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LevelGridRow(
                rowLevels = firstRow,
                selectedLevel = selectedLevel,
                onSelectLevel = onSelectLevel,
            )
            LevelGridRow(
                rowLevels = secondRow,
                selectedLevel = selectedLevel,
                onSelectLevel = onSelectLevel,
            )
        }

        // Animated Live District Preview Card (fills remaining space cleanly without scrolling!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = activeLevel,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(100))
                    } else {
                        val forward = targetState.level > initialState.level
                        (slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { if (forward) it / 5 else -it / 5 } +
                            fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(tween(160, easing = FastOutSlowInEasing)) { if (forward) -it / 5 else it / 5 } +
                                fadeOut(tween(120)))
                    }
                },
                label = "onboardingDistrictPreview",
            ) { level ->
                val formattedDist = level.cardio.formatDistance(useMiles).replace(" ", "\u00A0")
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.heroGoldTint,
                    borderColor = colors.borderInk,
                    borderWidth = 2.dp,
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Top Identity Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.heroGold)
                                    .border(1.5.dp, colors.borderInk, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "L${level.level}",
                                    style = typography.monoTitle,
                                    color = colors.heroGoldInk,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${level.district.zoneCode} · ${level.heroRank.uppercase()}",
                                    style = typography.monoPill,
                                    color = colors.skyOnTint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = level.district.name,
                                    style = typography.title,
                                    color = colors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            OpmPillBadge(
                                text = level.estimatedMinutes,
                                backgroundColor = colors.surface,
                                contentColor = colors.inkMuted,
                            )
                        }

                        // Tagline & Atmosphere
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = level.tagline,
                                style = typography.bodyBold,
                                color = colors.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = level.district.atmosphere,
                                style = typography.label,
                                color = colors.inkMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // 5-Column Push / Pull / Core / Legs / Run Micro-Grid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surface)
                                .border(1.dp, colors.borderSoft, RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OnboardingVolumeCol("PUSH", "${level.push.targetReps}", Modifier.weight(1f))
                            OnboardingVolumeCol("PULL", "${level.pull.targetReps}", Modifier.weight(1f))
                            OnboardingVolumeCol("CORE", "${level.core.targetReps}", Modifier.weight(1f))
                            OnboardingVolumeCol("LEGS", "${level.legs.targetReps}", Modifier.weight(1f))
                            OnboardingVolumeCol("RUN", formattedDist, Modifier.weight(1.25f))
                        }

                        // Recommended Split Pill
                        Text(
                            text = "Split: ${level.recommendedSplitSummary}",
                            style = typography.monoPill,
                            color = colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        OpmTactileButton(
            text = "Continue with Level $selectedLevel",
            onClick = onNext,
            variant = OpmButtonVariant.PRIMARY,
            height = 54.dp,
            trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 18.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun LevelGridRow(
    rowLevels: List<WorkoutLevel>,
    selectedLevel: Int,
    onSelectLevel: (Int) -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        rowLevels.forEach { level ->
            val isSelected = level.level == selectedLevel
            val tileShape = RoundedCornerShape(14.dp)
            val interaction = remember { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.92f else 1f,
                animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                label = "levelTileScale",
            )
            val bg by animateColorAsState(
                targetValue = if (isSelected) colors.heroGold else colors.surface,
                animationSpec = if (reduceMotion) tween(0) else tween(160),
                label = "levelTileBg",
            )
            val borderCol by animateColorAsState(
                targetValue = if (isSelected) colors.borderInk else colors.borderSoft,
                animationSpec = if (reduceMotion) tween(0) else tween(160),
                label = "levelTileBorder",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) colors.heroGoldInk else colors.ink,
                animationSpec = if (reduceMotion) tween(0) else tween(160),
                label = "levelTileFg",
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(tileShape)
                    .background(bg)
                    .border(if (isSelected) 2.dp else 1.5.dp, borderCol, tileShape)
                    .semantics {
                        this.selected = isSelected
                        this.role = Role.RadioButton
                        this.contentDescription = "Level ${level.level} ${level.district.name}"
                    }
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                    ) { onSelectLevel(level.level) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "L${level.level}",
                    style = typography.monoTitle,
                    color = fg,
                )
                Text(
                    text = level.rankBadgeCode,
                    style = typography.monoPill,
                    color = if (isSelected) colors.heroGoldInk.copy(alpha = 0.78f) else colors.inkMuted,
                )
            }
        }
    }
}

@Composable
private fun OnboardingVolumeCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = typography.monoPill,
            color = colors.inkMuted,
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = value,
            style = typography.monoPill,
            color = colors.ink,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * Step 3: Pick 2 Rest Days + Reminder + Hold-to-Commit Lock — 100% fits viewport height, zero scroll!
 */
@Composable
private fun OnboardingLockRestDaysStep(
    draftRestDays: Set<DayOfWeek>,
    notificationsEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    onToggleDay: (DayOfWeek) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onStepReminder: (Int) -> Unit,
    onHoldTick: () -> Unit,
    onCommitLock: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val isReadyToCommit = draftRestDays.size == RestDaySchedule.REQUIRED_REST_DAYS_COUNT
    val selectedSummary = draftRestDays.sortedBy { it.isoDayNumber }.joinToString(" & ") { it.fullName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Lock Your 2 Rest Days",
                style = typography.headline,
                color = colors.ink,
            )
            Text(
                text = "Pick 2 weekly recovery days. Wed & Sun keeps joints and shins fresh.",
                style = typography.body,
                color = colors.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // 1-Row Mon–Sun Tactile Day Selector Card
        OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    DayOfWeek.ordered.forEach { day ->
                        val isPicked = day in draftRestDays
                        val pillShape = RoundedCornerShape(13.dp)
                        val interaction = remember { MutableInteractionSource() }
                        val pressed by interaction.collectIsPressedAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (pressed) 0.92f else 1f,
                            animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                            label = "restDayScale",
                        )
                        val bg by animateColorAsState(
                            targetValue = if (isPicked) colors.zCitySkyTint else colors.surfaceTint,
                            animationSpec = if (reduceMotion) tween(0) else tween(160),
                            label = "restDayBg",
                        )
                        val borderCol by animateColorAsState(
                            targetValue = if (isPicked) colors.zCitySky else colors.borderSoft,
                            animationSpec = if (reduceMotion) tween(0) else tween(160),
                            label = "restDayBorder",
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(58.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(pillShape)
                                .background(bg)
                                .border(
                                    width = if (isPicked) 2.dp else 1.5.dp,
                                    color = borderCol,
                                    shape = pillShape,
                                )
                                .semantics {
                                    this.selected = isPicked
                                    this.contentDescription = "${day.fullName} rest day"
                                    this.role = Role.Checkbox
                                }
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                ) { onToggleDay(day) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = day.shortName,
                                style = typography.label,
                                color = if (isPicked) colors.skyOnTint else colors.ink,
                            )
                            Spacer(Modifier.height(4.dp))
                            if (isPicked) {
                                PadlockIcon(tint = colors.skyOnTint, size = 15.dp)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.borderSoft),
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isReadyToCommit) "Selected: $selectedSummary" else "Select 2 days (${draftRestDays.size}/2)",
                        style = typography.bodyBold,
                        color = if (isReadyToCommit) colors.ink else colors.streakRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    OpmPillBadge(
                        text = "${draftRestDays.size}/2",
                        backgroundColor = if (isReadyToCommit) colors.matchaMintTint else colors.streakRedTint,
                        contentColor = if (isReadyToCommit) colors.mintOnTint else colors.redOnTint,
                    )
                }
            }
        }

        // Compact Optional Daily Reminder Toggle + Inline Time Stepper
        OpmFlatCard(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
                ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.heroGoldTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        BellIcon(tint = colors.ink, size = 18.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Daily Reminder", style = typography.subtitle, color = colors.ink)
                        Text(text = "Optional — toggle off anytime", style = typography.label, color = colors.inkMuted)
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccentWhite,
                            checkedTrackColor = colors.matchaMint,
                            uncheckedThumbColor = colors.inkMuted,
                            uncheckedTrackColor = colors.surfaceTint,
                            uncheckedBorderColor = colors.borderSoft,
                        ),
                    )
                }

                AnimatedVisibility(
                    visible = notificationsEnabled,
                    enter = fadeIn(tween(180)) + expandVertically(),
                    exit = fadeOut(tween(140)) + shrinkVertically(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceTint)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TimeStepPill(
                            contentDesc = "30 minutes earlier",
                            onClick = { onStepReminder(-30) },
                        ) {
                            MinusIcon(tint = colors.ink, size = 15.dp)
                        }
                        Text(
                            text = formatReminderTime(reminderHour, reminderMinute),
                            style = typography.monoTitle,
                            color = colors.ink,
                        )
                        TimeStepPill(
                            contentDesc = "30 minutes later",
                            onClick = { onStepReminder(30) },
                        ) {
                            PlusIcon(tint = colors.ink, size = 15.dp)
                        }
                    }
                }
            }
        }

        // Concise Commitment Lock Notice Card
        OpmFlatCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.streakRedTint,
            borderColor = colors.streakRed,
            borderWidth = 1.5.dp,
            shape = RoundedCornerShape(16.dp),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.streakRed),
                    contentAlignment = Alignment.Center,
                ) {
                    PadlockIcon(tint = colors.onAccentWhite, size = 16.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Permanent Commitment Lock",
                        style = typography.subtitle,
                        color = colors.redOnTint,
                    )
                    Text(
                        text = "Once sealed, your 2 rest days stay locked — zero daily bargaining, and your streak stays protected.",
                        style = typography.label,
                        color = colors.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // 800ms Hold-to-Commit Lock Button pinned cleanly at bottom
        OpmHoldCommitButton(
            idleLabel = if (isReadyToCommit) "Hold 0.8s to Commit & Lock" else "Pick 2 Rest Days First",
            holdingLabel = "Sealing Lock...",
            enabled = isReadyToCommit,
            onProgressTick = onHoldTick,
            onCommit = onCommitLock,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun TimeStepPill(
    contentDesc: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val colors = OpmTheme.colors
    val reduceMotion = OpmTheme.reduceMotion
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
        label = "timeStepScale",
    )
    Box(
        modifier = Modifier
            .size(34.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.5.dp, colors.borderSoft, CircleShape)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}
