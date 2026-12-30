package com.opmworkout.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.RestDaySchedule
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.domain.formatReminderTime
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.mascot_hero_pop
import com.opmworkout.ui.components.BackArrowIcon
import com.opmworkout.ui.components.BellIcon
import com.opmworkout.ui.components.CheckmarkIcon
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top Progress Header (Zero menu chrome)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (step > 0) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.5.dp, colors.borderSoft, CircleShape)
                        .semantics {
                            contentDescription = "Previous step"
                            role = Role.Button
                        }
                        .clickable {
                            store.triggerLightTick()
                            step -= 1
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BackArrowIcon(tint = colors.ink, size = 20.dp)
                }
            } else {
                Spacer(Modifier.size(42.dp))
            }

            // 3-step segmented bar
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(3) { index ->
                    val filled = index <= step
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (filled) colors.heroGold else colors.surfaceTint)
                            .border(
                                width = 1.5.dp,
                                color = if (filled) colors.borderInk else colors.borderSoft,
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

        // Animated Step Content
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(120))
                } else {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(180)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(140)))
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

@Composable
private fun OnboardingWelcomeStep(
    onNext: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Framed Chibi Mascot Hero Window
        Box(
            modifier = Modifier
                .size(210.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(colors.heroGoldTint)
                .border(2.5.dp, colors.borderInk, RoundedCornerShape(28.dp)),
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
                    .padding(bottom = 10.dp),
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "Train Like a Hero,\nWithout Burnout",
            style = typography.display,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "A balanced, honest One-Punch Man progression designed to build real strength, protect your joints, and keep every streak sustainable.",
            style = typography.body,
            color = colors.inkMuted,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(22.dp))

        // 3 Balanced Highlights
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OnboardingHighlightRow(
                badgeBg = colors.heroGoldTint,
                icon = { DumbbellPushIcon(tint = colors.ink, size = 20.dp) },
                title = "5 Balanced Pillars",
                subtitle = "Push, Pull, Core, Legs & Run with spine-safe and no-equipment swaps.",
            )
            OnboardingHighlightRow(
                badgeBg = colors.zCitySkyTint,
                icon = { ZCityMapIcon(tint = colors.zCitySky, size = 20.dp) },
                title = "10 Z-City Districts",
                subtitle = "Advance from Apartment Balcony (L1) to Sky Limit Summit (L10) at your pace.",
            )
            OnboardingHighlightRow(
                badgeBg = colors.matchaMintTint,
                icon = { PadlockIcon(tint = colors.matchaMint, size = 20.dp) },
                title = "2 Locked Rest Days",
                subtitle = "Built-in recovery protects your shins, shoulders, and active streak.",
            )
        }

        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(20.dp))

        OpmTactileButton(
            text = "Let's Get Ready",
            onClick = onNext,
            variant = OpmButtonVariant.PRIMARY,
            trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 18.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun OnboardingHighlightRow(
    badgeBg: androidx.compose.ui.graphics.Color,
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBg)
                    .border(1.5.dp, colors.borderSoft, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                icon()
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = typography.subtitle, color = colors.ink)
                Spacer(Modifier.height(2.dp))
                Text(text = subtitle, style = typography.body, color = colors.inkMuted)
            }
        }
    }
}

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

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Pick Your Starting District",
                style = typography.headline,
                color = colors.ink,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Start where reps feel clean and controlled. You can switch levels anytime.",
                style = typography.body,
                color = colors.inkMuted,
            )
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(levels, key = { it.level }) { level ->
                val isSelected = level.level == selectedLevel
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = if (isSelected) colors.heroGoldTint else colors.surface,
                    borderColor = if (isSelected) colors.borderInk else colors.borderSoft,
                    borderWidth = if (isSelected) 2.dp else 1.5.dp,
                    onClick = { onSelectLevel(level.level) },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) colors.heroGold else colors.surfaceTint)
                                .border(
                                    1.5.dp,
                                    if (isSelected) colors.borderInk else colors.borderSoft,
                                    RoundedCornerShape(14.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "L${level.level}",
                                style = typography.monoTitle,
                                color = if (isSelected) colors.heroGoldInk else colors.ink,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = level.district.name,
                                    style = typography.subtitle,
                                    color = colors.ink,
                                )
                                Text(
                                    text = level.heroRank,
                                    style = typography.label,
                                    color = colors.inkMuted,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${level.push.targetReps} Push · ${level.pull.targetReps} Pull · ${level.core.targetReps} Core · ${level.legs.targetReps} Legs · ${level.cardio.formatDistance(useMiles).replace(" ", "\u00A0")}",
                                style = typography.monoPill,
                                color = colors.inkMuted,
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(colors.matchaMint),
                                contentAlignment = Alignment.Center,
                            ) {
                                CheckmarkIcon(tint = colors.onAccentWhite, size = 16.dp)
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.canvas)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            OpmTactileButton(
                text = "Continue with Level $selectedLevel",
                onClick = onNext,
                variant = OpmButtonVariant.PRIMARY,
                trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 18.dp) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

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
    val isReadyToCommit = draftRestDays.size == RestDaySchedule.REQUIRED_REST_DAYS_COUNT
    val selectedSummary = draftRestDays.sortedBy { it.isoDayNumber }.joinToString(" & ") { it.fullName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column {
            Text(
                text = "Lock Your 2 Rest Days",
                style = typography.headline,
                color = colors.ink,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Pick exactly 2 weekly rest days. Wed & Sun splits the week cleanly so joints and shins stay fresh.",
                style = typography.body,
                color = colors.inkMuted,
            )
        }

        // 7-Day Selector Pills
        OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DayOfWeek.ordered.forEach { day ->
                        val isPicked = day in draftRestDays
                        val pillShape = RoundedCornerShape(14.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(pillShape)
                                .background(if (isPicked) colors.zCitySkyTint else colors.surfaceTint)
                                .border(
                                    width = if (isPicked) 2.dp else 1.5.dp,
                                    color = if (isPicked) colors.zCitySky else colors.borderSoft,
                                    shape = pillShape,
                                )
                                .semantics {
                                    this.selected = isPicked
                                    this.contentDescription = "${day.fullName} rest day"
                                    this.role = Role.Checkbox
                                }
                                .clickable { onToggleDay(day) },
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
                                PadlockIcon(tint = colors.skyOnTint, size = 16.dp)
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
                    )
                    OpmPillBadge(
                        text = "${draftRestDays.size}/2",
                        backgroundColor = if (isReadyToCommit) colors.matchaMintTint else colors.streakRedTint,
                        contentColor = if (isReadyToCommit) colors.mintOnTint else colors.redOnTint,
                    )
                }
            }
        }

        // Optional Daily Reminder Toggle + Time Stepper (100% disableable)
        OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.heroGoldTint),
                        contentAlignment = Alignment.Center,
                    ) {
                        BellIcon(tint = colors.ink, size = 20.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Daily Training Reminder", style = typography.subtitle, color = colors.ink)
                        Text(text = "Optional — turn off anytime in Settings", style = typography.label, color = colors.inkMuted)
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

                if (notificationsEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.surfaceTint)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TimeStepPill(
                            contentDesc = "30 minutes earlier",
                            onClick = { onStepReminder(-30) },
                        ) {
                            MinusIcon(tint = colors.ink, size = 16.dp)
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
                            PlusIcon(tint = colors.ink, size = 16.dp)
                        }
                    }
                }
            }
        }

        // Commitment Lock Notice Card
        OpmFlatCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.streakRedTint,
            borderColor = colors.streakRed,
            borderWidth = 1.5.dp,
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.streakRed),
                    contentAlignment = Alignment.Center,
                ) {
                    PadlockIcon(tint = colors.onAccentWhite, size = 18.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Permanent Commitment Lock",
                        style = typography.subtitle,
                        color = colors.redOnTint,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Once sealed, your 2 rest days stay locked so there is zero daily bargaining. Locked rest days automatically protect your streak!",
                        style = typography.body,
                        color = colors.ink,
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // 800ms Hold-to-Commit Lock Button
        OpmHoldCommitButton(
            idleLabel = if (isReadyToCommit) "Hold 0.8s to Commit & Lock" else "Pick 2 Rest Days First",
            holdingLabel = "Sealing Lock...",
            enabled = isReadyToCommit,
            onProgressTick = onHoldTick,
            onCommit = onCommitLock,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun TimeStepPill(
    contentDesc: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val colors = OpmTheme.colors
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.5.dp, colors.borderSoft, CircleShape)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}
