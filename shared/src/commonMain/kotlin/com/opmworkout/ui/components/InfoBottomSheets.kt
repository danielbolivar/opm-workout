package com.opmworkout.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.CalendarDate
import com.opmworkout.domain.CalendarDayEntry
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.DayStatus
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme

/**
 * Animated modal bottom sheet overlay with smooth scrim fade and crisp spring slide-up.
 */
@Composable
fun OpmAnimatedBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = OpmTheme.colors
    val reduceMotion = OpmTheme.reduceMotion

    Box(modifier = modifier.fillMaxSize()) {
        // Scrim fade
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(if (reduceMotion) 100 else 220)),
            exit = fadeOut(tween(if (reduceMotion) 100 else 180)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x990D1224))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            )
        }

        // Spring slide-up sheet body
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = if (reduceMotion) {
                fadeIn(tween(120))
            } else {
                slideInVertically(animationSpec = OpmMotion.SheetSpring) { it } + fadeIn(tween(180))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(100))
            } else {
                slideOutVertically(tween(200)) { it } + fadeOut(tween(160))
            },
        ) {
            val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sheetShape)
                    .background(colors.canvas)
                    .border(width = 2.dp, color = colors.borderInk, shape = sheetShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Drag Handle Indicator
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(colors.borderSoft),
                )
                content()
            }
        }
    }
}

/**
 * Interactive Bottom Sheet opened when tapping the `🔒 W·S` Rest Oath pill in Pocket Dojo.
 * Displays your 2 permanently locked rest days, commitment date, countdown to next rest day,
 * and why rest protects joints & streak.
 */
@Composable
fun RestOathSheetContent(
    state: OpmUiState,
    onDismiss: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val schedule = state.restDaySchedule
    val lockedDays = schedule.sortedRestDays
    val committedDate = schedule.committedAtEpochDay?.let { CalendarDate.fromEpochDay(it) }
    val committedLabel = committedDate?.let {
        "Committed ${it.formatShort()}, ${it.year}"
    } ?: "Sealed at Onboarding"

    val nextRestCountdown = if (state.streak.isTodayRestDay) {
        "Today is your locked rest day — enjoy full recovery!"
    } else {
        val nextOffset = (1..7).firstOrNull { offset ->
            schedule.isRestDay(state.todayEpochDay + offset)
        }
        val nextDay = nextOffset?.let { DayOfWeek.fromEpochDay(state.todayEpochDay + it) }
        when {
            nextOffset == 1 && nextDay != null -> "Tomorrow · ${nextDay.fullName}"
            nextOffset != null && nextDay != null -> "In $nextOffset days · ${nextDay.fullName}"
            else -> schedule.formattedDaysSummary()
        }
    }

    // Header Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.zCitySkyTint)
                .border(1.5.dp, colors.zCitySky, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            PadlockIcon(tint = colors.skyOnTint, size = 22.dp, filled = true)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Rest Day Oath",
                style = typography.headline,
                color = colors.ink,
            )
            Text(
                text = committedLabel,
                style = typography.label,
                color = colors.inkMuted,
            )
        }
        OpmPillBadge(
            text = "SEALED",
            backgroundColor = colors.streakRedTint,
            contentColor = colors.redOnTint,
        )
    }

    // 2 Permanently Locked Rest Days
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        lockedDays.forEach { day ->
            val isToday = day == state.todayDayOfWeek
            OpmFlatCard(
                modifier = Modifier.weight(1f),
                backgroundColor = if (isToday) colors.matchaMintTint else colors.zCitySkyTint,
                borderColor = if (isToday) colors.matchaMint else colors.zCitySky,
                borderWidth = 2.dp,
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PadlockIcon(
                        tint = if (isToday) colors.mintOnTint else colors.skyOnTint,
                        size = 16.dp,
                        filled = true,
                    )
                    Column {
                        Text(
                            text = day.fullName,
                            style = typography.subtitle,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isToday) "ACTIVE TODAY" else "LOCKED REST",
                            style = typography.monoPill,
                            color = if (isToday) colors.mintOnTint else colors.skyOnTint,
                        )
                    }
                }
            }
        }
    }

    // Countdown to Next Rest Day
    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surface,
        borderColor = colors.borderSoft,
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colors.matchaMintTint),
                contentAlignment = Alignment.Center,
            ) {
                TeaCupIcon(tint = colors.mintOnTint, size = 18.dp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEXT REST DAY",
                    style = typography.monoPill,
                    color = colors.inkMuted,
                )
                Text(
                    text = nextRestCountdown,
                    style = typography.bodyBold,
                    color = colors.ink,
                )
            }
        }
    }

    // Why Rest Protects Joints & Streak
    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surfaceTint,
        borderColor = colors.borderSoft,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Why Locked Rest Days Matter",
                style = typography.subtitle,
                color = colors.ink,
            )
            Text(
                text = "• Tendons, shins, and shoulders rebuild between hard sessions so you train 5 days/week pain-free.",
                style = typography.body,
                color = colors.inkMuted,
            )
            Text(
                text = "• Locked rest days automatically protect and extend your active streak with zero daily bargaining.",
                style = typography.body,
                color = colors.inkMuted,
            )
        }
    }

    OpmTactileButton(
        text = "Got It",
        onClick = onDismiss,
        variant = OpmButtonVariant.PRIMARY,
        height = 50.dp,
        lipDepth = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Interactive Bottom Sheet opened when tapping the Streak Flame pill in Pocket Dojo or Z-City.
 * Shows current streak, longest streak, total workouts, total protected rest days, and weekly flame summary.
 */
@Composable
fun StreakDetailSheetContent(
    state: OpmUiState,
    onDismiss: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val streak = state.streak

    val statusSubtitle = when {
        streak.isTodayRestDay && streak.currentStreak > 0 -> "Streak protected on your locked rest day!"
        streak.isTodayRestDay -> "Rest day active — ready for your next training day."
        streak.isStreakAtRisk -> "Complete today's 5 pillars to keep your flame burning!"
        streak.isTodayCompleted -> "Today's training complete — flame is blazing!"
        streak.currentStreak > 0 -> "Momentum is rolling — keep stacking clean days."
        else -> "Finish today's 5 pillars to ignite your hero streak."
    }

    val weekTrained = streak.weeklyStrip.count { it.status == DayStatus.COMPLETED }
    val weekProtected = streak.weeklyStrip.count {
        it.status == DayStatus.REST_PROTECTED || it.status == DayStatus.REST_BONUS_COMPLETED
    }

    // Header Row
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.streakRedTint)
                .border(1.5.dp, colors.streakRed, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            FlameIcon(tint = colors.streakRed, size = 24.dp, innerTint = colors.heroGold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hero Streak",
                style = typography.headline,
                color = colors.ink,
            )
            Text(
                text = statusSubtitle,
                style = typography.label,
                color = colors.inkMuted,
            )
        }
    }

    // 2x2 Key Streak Metrics
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StreakMetricTile(
                label = "Current Streak",
                value = "${streak.currentStreak}d",
                bg = colors.streakRedTint,
                border = colors.streakRed.copy(alpha = 0.55f),
                valueColor = colors.redOnTint,
                modifier = Modifier.weight(1f),
            )
            StreakMetricTile(
                label = "Longest Streak",
                value = "${streak.longestStreak}d",
                bg = colors.heroGoldTint,
                border = colors.heroGoldLip.copy(alpha = 0.65f),
                valueColor = colors.ink,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StreakMetricTile(
                label = "Total Workouts",
                value = "${streak.totalWorkoutsCompleted}",
                bg = colors.matchaMintTint,
                border = colors.matchaMint.copy(alpha = 0.55f),
                valueColor = colors.mintOnTint,
                modifier = Modifier.weight(1f),
            )
            StreakMetricTile(
                label = "Protected Rest",
                value = "${streak.totalRestDaysProtected}",
                bg = colors.zCitySkyTint,
                border = colors.zCitySky.copy(alpha = 0.55f),
                valueColor = colors.skyOnTint,
                modifier = Modifier.weight(1f),
            )
        }
    }

    // Weekly Flame Summary Card
    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.surface,
        borderColor = colors.borderSoft,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "This Week's Flame",
                    style = typography.subtitle,
                    color = colors.ink,
                )
                Text(
                    text = "$weekTrained trained · $weekProtected rest",
                    style = typography.monoPill,
                    color = colors.inkMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                streak.weeklyStrip.forEach { entry ->
                    val (bg, border, fg) = when (entry.status) {
                        DayStatus.COMPLETED -> Triple(colors.matchaMint, colors.matchaMintLip, colors.onAccentWhite)
                        DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                            Triple(colors.zCitySkyTint, colors.zCitySky, colors.skyOnTint)
                        DayStatus.TODAY_PENDING -> Triple(colors.heroGold, colors.borderInk, colors.heroGoldInk)
                        else -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(12.dp))
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = entry.dayOfWeek.singleLetter,
                            style = typography.monoPill,
                            color = fg,
                        )
                        Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                            when (entry.status) {
                                DayStatus.COMPLETED -> FlameIcon(
                                    tint = colors.onAccentWhite,
                                    size = 13.dp,
                                    innerTint = colors.heroGold,
                                )
                                DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                    PadlockIcon(tint = fg, size = 12.dp)
                                DayStatus.TODAY_PENDING -> Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colors.heroGoldInk),
                                )
                                else -> Box(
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

    OpmTactileButton(
        text = "Keep Going",
        onClick = onDismiss,
        variant = OpmButtonVariant.PRIMARY,
        height = 50.dp,
        lipDepth = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Interactive Bottom Sheet opened from the borderless Next Dojo Upgrade Ring Strip on Z-City.
 * Features an open 3-metric stat row (zero stacked boxes), connected 28-day Rhythm Calendar,
 * and a living Dojo Evolution Stage Bar.
 */
@Composable
fun DojoCalendarSheetContent(
    state: OpmUiState,
    onDismiss: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val streak = state.streak
    val unlockedCount = state.unlockedMilestones.size
    val totalMilestones = state.allMilestones.size.coerceAtLeast(1)
    val evolutionFraction = (unlockedCount.toFloat() / totalMilestones.toFloat()).coerceIn(0f, 1f)
    val animatedEvoFill by animateFloatAsState(
        targetValue = evolutionFraction,
        animationSpec = if (reduceMotion) tween(0) else tween(480, easing = FastOutSlowInEasing),
        label = "dojoEvolutionFill",
    )

    val evolutionStage = when (unlockedCount) {
        0, 1 -> 1
        2, 3 -> 2
        4, 5 -> 3
        6, 7, 8 -> 4
        else -> 5
    }
    val stageName = when (evolutionStage) {
        1 -> "Balcony Foundation"
        2 -> "Neighborhood Dojo"
        3 -> "Z-City Training Hall"
        4 -> "Hero Association Annex"
        else -> "Sky Limit Sanctuary"
    }

    // Header
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Dojo Calendar & Evolution",
                style = typography.headline,
                color = colors.ink,
            )
            Text(
                text = "Real training rhythm & earned sanctuary growth",
                style = typography.label,
                color = colors.inkMuted,
            )
        }
        OpmPillBadge(
            text = "$unlockedCount/$totalMilestones",
            backgroundColor = colors.heroGoldTint,
            contentColor = colors.ink,
            leadingIcon = { tint -> TrophyIcon(tint = tint, size = 14.dp) },
        )
    }

    // Open 3-Metric Stat Row (No stacked boxes!)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OpenStatColumn(
            value = "${streak.currentStreak}d",
            label = "Current Streak",
            valueColor = colors.redOnTint,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(34.dp)
                .background(colors.borderSoft),
        )
        OpenStatColumn(
            value = "${streak.longestStreak}d",
            label = "Best Streak",
            valueColor = colors.ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(34.dp)
                .background(colors.borderSoft),
        )
        OpenStatColumn(
            value = "${streak.totalWorkoutsCompleted}",
            label = "Total Workouts",
            valueColor = colors.mintOnTint,
            modifier = Modifier.weight(1f),
        )
    }

    HorizontalDivider(color = colors.borderSoft.copy(alpha = 0.7f))

    // Clean 28-Day Rhythm Calendar with Connected Streak Pills & Blue Locked Rest Markers
    Connected28DayCalendar(entries = streak.recentMonthGrid)

    HorizontalDivider(color = colors.borderSoft.copy(alpha = 0.7f))

    // Dojo Evolution Stage Bar (Stage X of 5 gradient fill bar + earned upgrades summary)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "STAGE $evolutionStage OF 5 · ${stageName.uppercase()}",
                    style = typography.monoPill,
                    color = colors.skyOnTint,
                )
                Text(
                    text = if (unlockedCount == 0) {
                        "Complete your first workout to unlock the Sunny Tatami Mat"
                    } else {
                        val latestNames = state.unlockedMilestones.takeLast(2).joinToString(" · ") { it.name }
                        "Earned: $latestNames"
                    },
                    style = typography.label,
                    color = colors.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "${(evolutionFraction * 100).toInt()}%",
                style = typography.monoTitle,
                color = colors.ink,
            )
        }

        // Gradient Fill Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.surfaceTint)
                .border(1.dp, colors.borderSoft, RoundedCornerShape(999.dp)),
        ) {
            val fillWidth = animatedEvoFill.coerceIn(0f, 1f)
            if (fillWidth > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(colors.heroGold, colors.matchaMint),
                            ),
                        ),
                )
            }
        }
    }

    OpmTactileButton(
        text = "Done",
        onClick = onDismiss,
        variant = OpmButtonVariant.PRIMARY,
        height = 50.dp,
        lipDepth = 3.dp,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun OpenStatColumn(
    value: String,
    label: String,
    valueColor: Color,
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
            text = value,
            style = typography.monoHeadline,
            color = valueColor,
        )
        Text(
            text = label,
            style = typography.label,
            color = colors.inkMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Connected28DayCalendar(entries: List<CalendarDayEntry>) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    val leadingBlanks = entries.firstOrNull()?.let { it.dayOfWeek.isoDayNumber - 1 } ?: 0
    val cells: List<CalendarDayEntry?> = List(leadingBlanks) { null } + entries
    val trailingBlanks = (7 - (cells.size % 7)) % 7
    val paddedCells = cells + List(trailingBlanks) { null }
    val rows = paddedCells.chunked(7)

    fun isStreakFilled(entry: CalendarDayEntry?): Boolean =
        entry?.status == DayStatus.COMPLETED ||
            entry?.status == DayStatus.REST_PROTECTED ||
            entry?.status == DayStatus.REST_BONUS_COMPLETED

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "28-Day Rhythm",
                style = typography.title,
                color = colors.ink,
            )
            Text(
                text = "LAST 4 WEEKS",
                style = typography.monoPill,
                color = colors.inkMuted,
            )
        }

        // Weekday header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DayOfWeek.ordered.forEach { dow ->
                Text(
                    text = dow.singleLetter,
                    style = typography.monoPill,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Calendar grid rows with connected streak pill corners
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    week.forEachIndexed { colIndex, cell ->
                        if (cell == null) {
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                        } else {
                            val leftConnected = colIndex > 0 && isStreakFilled(cell) && isStreakFilled(week[colIndex - 1])
                            val rightConnected = colIndex < week.lastIndex && isStreakFilled(cell) && isStreakFilled(week[colIndex + 1])
                            val cellShape = RoundedCornerShape(
                                topStart = if (leftConnected) 4.dp else 11.dp,
                                bottomStart = if (leftConnected) 4.dp else 11.dp,
                                topEnd = if (rightConnected) 4.dp else 11.dp,
                                bottomEnd = if (rightConnected) 4.dp else 11.dp,
                            )

                            val (bg, border, fg) = when (cell.status) {
                                DayStatus.COMPLETED -> Triple(colors.matchaMint, colors.matchaMintLip, colors.onAccentWhite)
                                DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                    Triple(colors.zCitySkyTint, colors.zCitySky, colors.skyOnTint)
                                DayStatus.TODAY_PENDING -> Triple(colors.heroGold, colors.borderInk, colors.heroGoldInk)
                                else -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(cellShape)
                                    .background(bg)
                                    .border(
                                        width = if (cell.status == DayStatus.TODAY_PENDING) 2.dp else 1.dp,
                                        color = border,
                                        shape = cellShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                when (cell.status) {
                                    DayStatus.COMPLETED -> CheckmarkIcon(tint = fg, size = 14.dp)
                                    DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                        PadlockIcon(tint = fg, size = 12.dp)
                                    else -> Text(
                                        text = "${cell.date.dayOfMonth}",
                                        style = typography.monoPill,
                                        color = fg,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compact legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CalendarLegendItem(color = colors.matchaMint, label = "Trained")
            CalendarLegendItem(color = colors.zCitySky, label = "Locked Rest")
            CalendarLegendItem(color = colors.heroGold, label = "Today")
        }
    }
}

@Composable
private fun CalendarLegendItem(color: Color, label: String) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(text = label, style = typography.label, color = colors.inkMuted)
    }
}

/**
 * Interactive Bottom Sheet opened when tapping any Stepping Stone (L1–L10) along the Z-City Ribbon Road.
 */
@Composable
fun DistrictDetailSheetContent(
    level: WorkoutLevel,
    currentLevel: Int,
    useMiles: Boolean,
    onSwitchLevel: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val isCurrent = level.level == currentLevel
    val isCompleted = level.level < currentLevel

    val badgeBg = when {
        isCurrent -> colors.heroGold
        isCompleted -> colors.matchaMint
        else -> colors.surfaceTint
    }
    val badgeFg = when {
        isCurrent -> colors.heroGoldInk
        isCompleted -> colors.onAccentWhite
        else -> colors.ink
    }
    val badgeBorder = when {
        isCurrent -> colors.borderInk
        isCompleted -> colors.matchaMintLip
        else -> colors.borderSoft
    }

    // Header Row: District badge + Zone/Rank + Title + Duration
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(badgeBg)
                .border(2.dp, badgeBorder, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "L${level.level}",
                style = typography.monoTitle,
                color = badgeFg,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${level.district.zoneCode} · ${level.heroRank}",
                style = typography.monoPill,
                color = if (isCurrent) colors.skyOnTint else colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = level.district.name,
                style = typography.headline,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        OpmPillBadge(
            text = level.estimatedMinutes,
            backgroundColor = colors.surfaceTint,
            contentColor = colors.inkMuted,
        )
    }

    // Tagline & Atmosphere
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = level.tagline,
            style = typography.bodyBold,
            color = colors.ink,
        )
        Text(
            text = level.district.atmosphere,
            style = typography.body,
            color = colors.inkMuted,
        )
    }

    // 5-Column PUSH / PULL / CORE / LEGS / RUN Breakdown
    val formattedDist = level.cardio.formatDistance(useMiles).replace(" ", "\u00A0")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.5.dp, colors.borderSoft, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DistrictBreakdownCol("PUSH", "${level.push.targetReps}", Modifier.weight(1f))
        DistrictBreakdownCol("PULL", "${level.pull.targetReps}", Modifier.weight(1f))
        DistrictBreakdownCol("CORE", "${level.core.targetReps}", Modifier.weight(1f))
        DistrictBreakdownCol("LEGS", "${level.legs.targetReps}", Modifier.weight(1f))
        DistrictBreakdownCol("RUN", formattedDist, Modifier.weight(1.25f))
    }

    // Split prescription summary
    Text(
        text = "Recommended Split: ${level.recommendedSplitSummary}",
        style = typography.monoPill,
        color = colors.inkMuted,
    )

    // Action CTA
    if (isCurrent) {
        OpmTactileButton(
            text = "Current Active Level",
            onClick = onDismiss,
            variant = OpmButtonVariant.COMPLETE,
            height = 52.dp,
            lipDepth = 4.dp,
            leadingIcon = { tint -> CheckmarkIcon(tint = tint, size = 18.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        OpmTactileButton(
            text = "Switch to Level ${level.level}",
            onClick = onSwitchLevel,
            variant = OpmButtonVariant.PRIMARY,
            height = 52.dp,
            lipDepth = 4.dp,
            trailingIcon = { tint -> ChevronRightIcon(tint = tint, size = 18.dp) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DistrictBreakdownCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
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
            style = typography.monoTitle,
            color = colors.ink,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun StreakMetricTile(
    label: String,
    value: String,
    bg: Color,
    border: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    OpmFlatCard(
        modifier = modifier,
        backgroundColor = bg,
        borderColor = border,
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = typography.monoHeadline,
                color = valueColor,
            )
            Text(
                text = label,
                style = typography.label,
                color = colors.inkMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
