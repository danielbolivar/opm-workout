package com.opmworkout.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.GITHUB_REPO_NAME
import com.opmworkout.domain.GITHUB_REPO_OWNER
import com.opmworkout.domain.ThemeMode
import com.opmworkout.domain.UpdateCheckState
import com.opmworkout.domain.formatReminderTime
import com.opmworkout.platform.PlatformBackHandler
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.MinusIcon
import com.opmworkout.ui.components.OpmButtonVariant
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmSegmentedToggle
import com.opmworkout.ui.components.OpmTactileButton
import com.opmworkout.ui.components.PadlockIcon
import com.opmworkout.ui.components.PlusIcon
import com.opmworkout.ui.components.UpdateArrowIcon
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme

@Composable
fun SettingsScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
    onRequestThemeChange: (ThemeMode, Offset) -> Unit = { mode, _ -> store.setThemeMode(mode) },
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val prefs = state.preferences

    // 0 = closed, 1 = first confirmation, 2 = final confirmation
    var resetDialogStep by rememberSaveable { mutableIntStateOf(0) }

    PlatformBackHandler(enabled = resetDialogStep > 0) {
        resetDialogStep = 0
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header (clean title only — version appears once in the In-App Updates / App Info card)
        item {
            Text(
                text = "Settings",
                style = typography.display,
                color = colors.ink,
            )
        }

        // 1. Permanently Locked Rest Days Card (Crimson tint + Padlock, non-editable!)
        item {
            OpmFlatCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = colors.streakRedTint,
                borderColor = colors.streakRed,
                borderWidth = 2.dp,
                onClick = {
                    store.attemptChangeLockedRestDays(state.restDaySchedule.restDays)
                },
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
                            .background(colors.streakRed),
                        contentAlignment = Alignment.Center,
                    ) {
                        PadlockIcon(tint = colors.onAccentWhite, size = 22.dp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LOCKED REST DAYS",
                            style = typography.monoPill,
                            color = colors.redOnTint,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${state.restDaySchedule.formattedDaysSummary()} · Permanently Locked",
                            style = typography.title,
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Locked at onboarding to protect your discipline and streak. Only a full journey reset clears this seal.",
                            style = typography.label,
                            color = colors.inkMuted,
                        )
                    }
                }
            }
        }

        // 2. Notifications & Feel
        item {
            SettingsSectionHeader(title = "Notifications & Feel")
            Spacer(Modifier.height(8.dp))
            OpmFlatCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
                    ),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsSwitchRow(
                        title = "Daily Reminder",
                        subtitle = "Optional gentle training ping — turn off anytime",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { store.setNotificationsEnabled(it) },
                    )

                    AnimatedVisibility(
                        visible = prefs.notificationsEnabled,
                        enter = fadeIn(tween(180)) + expandVertically(),
                        exit = fadeOut(tween(140)) + shrinkVertically(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceTint)
                                .border(1.dp, colors.borderSoft, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Reminder Time",
                                style = typography.bodyBold,
                                color = colors.ink,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                StepCircleButton(
                                    contentDesc = "30 minutes earlier",
                                    onClick = {
                                        val total = ((prefs.reminderHour * 60 + prefs.reminderMinute) - 30 + 1440) % 1440
                                        store.setReminderTime(total / 60, total % 60)
                                    },
                                ) {
                                    MinusIcon(tint = colors.ink, size = 15.dp)
                                }
                                Text(
                                    text = formatReminderTime(prefs.reminderHour, prefs.reminderMinute),
                                    style = typography.monoTitle,
                                    color = colors.ink,
                                )
                                StepCircleButton(
                                    contentDesc = "30 minutes later",
                                    onClick = {
                                        val total = ((prefs.reminderHour * 60 + prefs.reminderMinute) + 30) % 1440
                                        store.setReminderTime(total / 60, total % 60)
                                    },
                                ) {
                                    PlusIcon(tint = colors.ink, size = 15.dp)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.borderSoft)

                    SettingsSwitchRow(
                        title = "Haptic Feedback",
                        subtitle = "Tactile ticks on sets, tabs, and rest timer alerts",
                        checked = prefs.hapticsEnabled,
                        onCheckedChange = { store.setHapticsEnabled(it) },
                    )

                    HorizontalDivider(color = colors.borderSoft)

                    SettingsSwitchRow(
                        title = "Reduce Motion",
                        subtitle = "Replace spatial animations with crisp fades",
                        checked = prefs.reduceMotion,
                        onCheckedChange = { store.setReduceMotion(it) },
                    )

                    HorizontalDivider(color = colors.borderSoft)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Appearance Theme",
                            style = typography.subtitle,
                            color = colors.ink,
                        )
                        OpmSegmentedToggle(
                            options = listOf(
                                ThemeMode.SYSTEM to "System",
                                ThemeMode.LIGHT to "Light",
                                ThemeMode.DARK to "Dark",
                            ),
                            selected = prefs.themeMode,
                            onSelect = { store.setThemeMode(it) },
                            onSelectWithOrigin = { mode, origin ->
                                onRequestThemeChange(mode, origin)
                            },
                        )
                    }
                }
            }
        }

        // 3. Balanced Exercise Preferences
        item {
            SettingsSectionHeader(title = "Balanced Exercise Preferences")
            Spacer(Modifier.height(8.dp))
            OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsSwitchRow(
                        title = "Spine-Safe Core Default",
                        subtitle = "Dead Bugs, Bird-Dogs & Planks instead of Classic Sit-ups",
                        checked = prefs.useSpineSafeCore,
                        onCheckedChange = { store.setUseSpineSafeCore(it) },
                    )

                    HorizontalDivider(color = colors.borderSoft)

                    SettingsSwitchRow(
                        title = "No-Equipment Pull Swap",
                        subtitle = "Use Doorway Towel Rows / Prone Y-T-W when no bar is handy",
                        checked = prefs.useNoEquipmentPull,
                        onCheckedChange = { store.setUseNoEquipmentPull(it) },
                    )

                    HorizontalDivider(color = colors.borderSoft)

                    SettingsSwitchRow(
                        title = "Indoor Cardio Swap",
                        subtitle = "Show low-impact indoor minutes instead of outdoor running",
                        checked = prefs.useIndoorCardio,
                        onCheckedChange = { store.setUseIndoorCardio(it) },
                    )

                    HorizontalDivider(color = colors.borderSoft)

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Distance Units",
                            style = typography.subtitle,
                            color = colors.ink,
                        )
                        OpmSegmentedToggle(
                            options = listOf(
                                false to "Kilometers (km)",
                                true to "Miles (mi)",
                            ),
                            selected = prefs.useMiles,
                            onSelect = { store.setUseMiles(it) },
                        )
                    }
                }
            }
        }

        // 4. In-App Updates Card (GitHub Releases)
        item {
            SettingsSectionHeader(title = "In-App Updates")
            Spacer(Modifier.height(8.dp))
            InAppUpdateCard(state = state, store = store)
        }

        // 5. Danger Zone — Reset All Progress with 2-step confirmation
        item {
            SettingsSectionHeader(title = "Danger Zone")
            Spacer(Modifier.height(8.dp))
            OpmFlatCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = colors.streakRed.copy(alpha = 0.6f),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text(
                            text = "Reset All Progress",
                            style = typography.subtitle,
                            color = colors.streakRed,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Erases all workout logs, streaks, earned milestones, and unlocks your rest days for a completely fresh hero start.",
                            style = typography.body,
                            color = colors.inkMuted,
                        )
                    }
                    OpmTactileButton(
                        text = "Reset All Progress",
                        onClick = {
                            store.triggerWarningBuzz()
                            resetDialogStep = 1
                        },
                        variant = OpmButtonVariant.COMMIT,
                        height = 48.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    // 2-Step Confirmation Dialog for Reset All Progress
    if (resetDialogStep == 1) {
        AlertDialog(
            onDismissRequest = { resetDialogStep = 0 },
            containerColor = colors.surface,
            titleContentColor = colors.ink,
            textContentColor = colors.inkMuted,
            title = {
                Text(text = "Reset your entire journey?", style = typography.title)
            },
            text = {
                Text(
                    text = "This will permanently clear your ${state.streak.totalWorkoutsCompleted} completed workouts, ${state.streak.currentStreak}-day streak, and locked rest days.",
                    style = typography.body,
                )
            },
            confirmButton = {
                TextButton(onClick = { resetDialogStep = 2 }) {
                    Text(text = "Continue", style = typography.bodyBold, color = colors.streakRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetDialogStep = 0 }) {
                    Text(text = "Cancel", style = typography.bodyBold, color = colors.inkMuted)
                }
            },
        )
    } else if (resetDialogStep == 2) {
        AlertDialog(
            onDismissRequest = { resetDialogStep = 0 },
            containerColor = colors.surface,
            titleContentColor = colors.streakRed,
            textContentColor = colors.ink,
            title = {
                Text(text = "Final Confirmation", style = typography.title)
            },
            text = {
                Text(
                    text = "This action cannot be undone. Are you sure you want to wipe all local OPM Workout data and restart onboarding?",
                    style = typography.body,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        resetDialogStep = 0
                        store.resetAllProgress()
                    },
                ) {
                    Text(text = "Yes, Reset Everything", style = typography.bodyBold, color = colors.streakRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { resetDialogStep = 0 }) {
                    Text(text = "Keep My Progress", style = typography.bodyBold, color = colors.ink)
                }
            },
        )
    }
}

@Composable
private fun InAppUpdateCard(
    state: OpmUiState,
    store: OpmAppStore,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val updateState = state.updateState

    OpmFlatCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (OpmTheme.reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
            ),
        backgroundColor = if (updateState is UpdateCheckState.UpdateAvailable) colors.zCitySkyTint else colors.surface,
        borderColor = if (updateState is UpdateCheckState.UpdateAvailable) colors.zCitySky else colors.borderSoft,
        borderWidth = if (updateState is UpdateCheckState.UpdateAvailable) 2.dp else 1.5.dp,
    ) {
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
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.zCitySkyTint)
                        .border(1.5.dp, colors.zCitySky, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    UpdateArrowIcon(tint = colors.skyOnTint, size = 20.dp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OPM Workout v${state.appVersion}",
                        style = typography.subtitle,
                        color = colors.ink,
                    )
                    Text(
                        text = "$GITHUB_REPO_OWNER/$GITHUB_REPO_NAME · MIT Open Source",
                        style = typography.monoPill,
                        color = colors.inkMuted,
                    )
                }
            }

            when (updateState) {
                UpdateCheckState.Idle -> {
                    Text(
                        text = "Check GitHub Releases anytime for new builds and improvements.",
                        style = typography.body,
                        color = colors.inkMuted,
                    )
                    OpmTactileButton(
                        text = "Check for Updates",
                        onClick = { store.checkForUpdates() },
                        variant = OpmButtonVariant.SECONDARY,
                        height = 48.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                UpdateCheckState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = colors.zCitySky,
                        )
                        Text(
                            text = "Checking GitHub Releases...",
                            style = typography.bodyBold,
                            color = colors.ink,
                        )
                    }
                }

                is UpdateCheckState.UpToDate -> {
                    OpmPillBadge(
                        text = "UP TO DATE · v${updateState.currentVersion}",
                        backgroundColor = colors.matchaMintTint,
                        contentColor = colors.mintOnTint,
                        borderColor = colors.matchaMint,
                        leadingIcon = { tint -> CheckmarkIcon(tint = tint, size = 14.dp) },
                    )
                    OpmTactileButton(
                        text = "Check Again",
                        onClick = { store.checkForUpdates() },
                        variant = OpmButtonVariant.SECONDARY,
                        height = 46.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is UpdateCheckState.NoReleasesYet -> {
                    Text(
                        text = "You're running v${updateState.currentVersion}. No newer public release has been published yet.",
                        style = typography.body,
                        color = colors.inkMuted,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OpmTactileButton(
                            text = "Check Again",
                            onClick = { store.checkForUpdates() },
                            variant = OpmButtonVariant.SECONDARY,
                            height = 46.dp,
                            lipDepth = 3.dp,
                            modifier = Modifier.weight(1f),
                        )
                        OpmTactileButton(
                            text = "Releases Page",
                            onClick = { store.openGitHubReleasesPage() },
                            variant = OpmButtonVariant.SKY,
                            height = 46.dp,
                            lipDepth = 3.dp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                is UpdateCheckState.Error -> {
                    Text(
                        text = updateState.message,
                        style = typography.body,
                        color = colors.streakRed,
                    )
                    OpmTactileButton(
                        text = "Try Again",
                        onClick = { store.checkForUpdates() },
                        variant = OpmButtonVariant.SECONDARY,
                        height = 46.dp,
                        lipDepth = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                is UpdateCheckState.UpdateAvailable -> {
                    OpmPillBadge(
                        text = "NEW VERSION · v${updateState.latestVersion}",
                        backgroundColor = colors.zCitySky,
                        contentColor = colors.onAccentWhite,
                        borderColor = colors.borderInk,
                    )
                    Text(
                        text = updateState.releaseTitle,
                        style = typography.title,
                        color = colors.ink,
                    )
                    if (updateState.releaseNotes.isNotBlank()) {
                        Text(
                            text = updateState.releaseNotes.take(280),
                            style = typography.body,
                            color = colors.inkMuted,
                        )
                    }
                    OpmTactileButton(
                        text = "Download Update",
                        onClick = { store.openUpdateReleasePage() },
                        variant = OpmButtonVariant.PRIMARY,
                        height = 50.dp,
                        lipDepth = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Text(
        text = title,
        style = typography.title,
        color = colors.ink,
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = typography.subtitle, color = colors.ink)
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, style = typography.label, color = colors.inkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccentWhite,
                checkedTrackColor = colors.matchaMint,
                uncheckedThumbColor = colors.inkMuted,
                uncheckedTrackColor = colors.surfaceTint,
                uncheckedBorderColor = colors.borderSoft,
            ),
        )
    }
}

@Composable
private fun StepCircleButton(
    contentDesc: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    val colors = OpmTheme.colors
    val reduceMotion = OpmTheme.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
        label = "stepCircleScale",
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
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}
