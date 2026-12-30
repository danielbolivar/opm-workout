package com.opmworkout.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.CalendarDayEntry
import com.opmworkout.domain.DayOfWeek
import com.opmworkout.domain.DayStatus
import com.opmworkout.domain.DojoMilestone
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.scene_zcity_riverside
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.FlameIcon
import com.opmworkout.ui.components.OpmCoPilotCard
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmSceneWindow
import com.opmworkout.ui.components.OpmSegmentedToggle
import com.opmworkout.ui.components.PadlockIcon
import com.opmworkout.ui.components.SparkleStarIcon
import com.opmworkout.ui.components.TrophyIcon
import com.opmworkout.ui.theme.OpmTheme

private enum class JourneySubTab {
    DISTRICTS,
    CALENDAR_DOJO,
}

@Composable
fun ZCityJourneyScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    var subTab by rememberSaveable { mutableStateOf(JourneySubTab.DISTRICTS) }

    val currentLevel = state.currentLevelSpec
    val highestReached = maxOf(state.preferences.highestLevelReached, currentLevel.level)
    val unlockedIds = state.unlockedMilestones.map { it.id }.toSet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Full-Bleed Rounded Z-City Panorama Header (unobstructed hero art!) + Current District Card below
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OpmSceneWindow(
                    drawable = Res.drawable.scene_zcity_riverside,
                    contentDescription = "Z-City 10-District Riverside panorama",
                    height = 196.dp,
                    cornerRadius = 24.dp,
                    borderWidth = 2.5.dp,
                    borderColor = colors.borderInk,
                ) {
                    // Top-left dark Z-CITY pill
                    OpmPillBadge(
                        text = "Z-CITY · 10 DISTRICTS",
                        backgroundColor = colors.sceneOverlayDark,
                        contentColor = Color(0xFFFFFFFF),
                        borderColor = colors.heroGold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                    )

                    // Top-right Streak & Total Workouts pill
                    OpmPillBadge(
                        text = "${state.streak.currentStreak}d · ${state.streak.totalWorkoutsCompleted} done",
                        backgroundColor = colors.sceneOverlayDark,
                        contentColor = colors.heroGold,
                        borderColor = colors.streakRed,
                        leadingIcon = { tint ->
                            FlameIcon(tint = colors.streakRed, size = 14.dp, innerTint = tint)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    )
                }

                // Current District Summary Card cleanly below panorama so hero mascot is 100% unobstructed
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.surface,
                    borderColor = colors.borderInk,
                    borderWidth = 2.dp,
                    shape = RoundedCornerShape(20.dp),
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
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.heroGold)
                                .border(1.5.dp, colors.borderInk, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "L${currentLevel.level}",
                                style = typography.monoTitle,
                                color = colors.heroGoldInk,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "LEVEL ${currentLevel.level} OF 10 · ${currentLevel.district.zoneCode}",
                                style = typography.monoPill,
                                color = colors.inkMuted,
                            )
                            Text(
                                text = currentLevel.district.name,
                                style = typography.title,
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentLevel.heroRank,
                                style = typography.label,
                                color = colors.skyOnTint,
                            )
                        }
                    }
                }
            }
        }

        // 2. Animated Segmented Pill Toggle: 10 Districts | Calendar & Dojo
        item {
            OpmSegmentedToggle(
                options = listOf(
                    JourneySubTab.DISTRICTS to "10 Districts",
                    JourneySubTab.CALENDAR_DOJO to "Calendar & Dojo",
                ),
                selected = subTab,
                onSelect = {
                    store.triggerLightTick()
                    subTab = it
                },
            )
        }

        if (subTab == JourneySubTab.DISTRICTS) {
            state.coPilotRecommendation?.let { rec ->
                item {
                    OpmCoPilotCard(
                        recommendation = rec,
                        onAccept = { store.acceptCoPilotLevelChange() },
                        onStay = { store.snoozeCoPilotRecommendation() },
                    )
                }
            }

            items(state.allLevels, key = { it.level }) { level ->
                val isCurrent = level.level == currentLevel.level
                val isReached = level.level < currentLevel.level || (level.level <= highestReached && !isCurrent)
                DistrictLadderCard(
                    level = level,
                    isCurrent = isCurrent,
                    isCompleted = isReached,
                    useMiles = state.preferences.useMiles,
                    onSwitchLevel = { store.setLevel(level.level) },
                )
            }
        } else {
            // Streak Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatBoxCard(
                        label = "Current Streak",
                        value = "${state.streak.currentStreak}",
                        accentColor = colors.streakRed,
                        tintBg = colors.streakRedTint,
                        modifier = Modifier.weight(1f),
                    )
                    StatBoxCard(
                        label = "Best Streak",
                        value = "${state.streak.longestStreak}",
                        accentColor = colors.heroGoldLip,
                        tintBg = colors.heroGoldTint,
                        modifier = Modifier.weight(1f),
                    )
                    StatBoxCard(
                        label = "Workouts",
                        value = "${state.streak.totalWorkoutsCompleted}",
                        accentColor = colors.matchaMintLip,
                        tintBg = colors.matchaMintTint,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 28-Day History Grid
            item {
                History28DayGridCard(entries = state.streak.recentMonthGrid)
            }

            // Earned Dojo Milestones Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = "Earned Dojo Milestones",
                            style = typography.title,
                            color = colors.ink,
                        )
                        Text(
                            text = "100% earned through real training & streaks.",
                            style = typography.label,
                            color = colors.inkMuted,
                        )
                    }
                    OpmPillBadge(
                        text = "${state.unlockedMilestones.size}/${state.allMilestones.size}",
                        backgroundColor = colors.heroGoldTint,
                        contentColor = colors.ink,
                        borderColor = colors.borderInk,
                        leadingIcon = { tint -> TrophyIcon(tint = tint, size = 14.dp) },
                    )
                }
            }

            // 2-column deterministic Milestone Grid
            val chunkedMilestones = state.allMilestones.chunked(2)
            items(chunkedMilestones) { rowPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowPair.forEach { milestone ->
                        MilestoneGridTile(
                            milestone = milestone,
                            isUnlocked = milestone.id in unlockedIds,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowPair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DistrictLadderCard(
    level: WorkoutLevel,
    isCurrent: Boolean,
    isCompleted: Boolean,
    useMiles: Boolean,
    onSwitchLevel: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    val cardBg = when {
        isCurrent -> colors.heroGoldTint
        isCompleted -> colors.matchaMintTint
        else -> colors.surface
    }
    val cardBorder = when {
        isCurrent -> colors.borderInk
        isCompleted -> colors.matchaMint
        else -> colors.borderSoft
    }
    val badgeBg = when {
        isCurrent -> colors.heroGold
        isCompleted -> colors.matchaMint
        else -> colors.surfaceTint
    }
    val badgeFg = when {
        isCurrent -> colors.heroGoldInk
        isCompleted -> colors.onAccentWhite
        else -> colors.inkMuted
    }

    OpmFlatCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = cardBg,
        borderColor = cardBorder,
        borderWidth = if (isCurrent) 2.dp else 1.5.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeBg)
                        .border(
                            1.5.dp,
                            if (isCurrent) colors.borderInk else cardBorder,
                            RoundedCornerShape(14.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCompleted) {
                        CheckmarkIcon(tint = badgeFg, size = 20.dp)
                    } else {
                        Text(
                            text = "L${level.level}",
                            style = typography.monoTitle,
                            color = badgeFg,
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = level.district.zoneCode,
                            style = typography.monoPill,
                            color = colors.inkMuted,
                        )
                        Text(
                            text = "· ${level.heroRank}",
                            style = typography.label,
                            color = colors.inkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = level.district.name,
                        style = typography.title,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (isCurrent) {
                    OpmPillBadge(
                        text = "CURRENT",
                        backgroundColor = colors.heroGold,
                        contentColor = colors.heroGoldInk,
                        borderColor = colors.borderInk,
                    )
                } else {
                    val btnShape = RoundedCornerShape(999.dp)
                    Box(
                        modifier = Modifier
                            .clip(btnShape)
                            .background(colors.surface)
                            .border(1.5.dp, colors.borderInk, btnShape)
                            .semantics { role = Role.Button }
                            .clickable(onClick = onSwitchLevel)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "Switch",
                            style = typography.label,
                            color = colors.ink,
                        )
                    }
                }
            }

            Text(
                text = level.district.atmosphere,
                style = typography.body,
                color = colors.inkMuted,
            )

            // Exact 5-pillar volume summary micro-grid (never wraps "km" awkwardly!)
            val formattedDist = level.cardio.formatDistance(useMiles).replace(" ", "\u00A0")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface.copy(alpha = if (colors.isDark) 0.55f else 0.85f))
                    .border(1.dp, colors.borderSoft, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DistrictVolumeColumn(label = "PUSH", value = "${level.push.targetReps}", modifier = Modifier.weight(1f))
                DistrictVolumeColumn(label = "PULL", value = "${level.pull.targetReps}", modifier = Modifier.weight(1f))
                DistrictVolumeColumn(label = "CORE", value = "${level.core.targetReps}", modifier = Modifier.weight(1f))
                DistrictVolumeColumn(label = "LEGS", value = "${level.legs.targetReps}", modifier = Modifier.weight(1f))
                DistrictVolumeColumn(label = "RUN", value = formattedDist, modifier = Modifier.weight(1.25f))
            }
        }
    }
}

@Composable
private fun DistrictVolumeColumn(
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

@Composable
private fun StatBoxCard(
    label: String,
    value: String,
    accentColor: Color,
    tintBg: Color,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    OpmFlatCard(
        modifier = modifier,
        backgroundColor = tintBg,
        borderColor = accentColor.copy(alpha = 0.55f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = typography.monoHeadline,
                color = colors.ink,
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

@Composable
private fun History28DayGridCard(entries: List<CalendarDayEntry>) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    val leadingBlanks = entries.firstOrNull()?.let { it.dayOfWeek.isoDayNumber - 1 } ?: 0
    val cells: List<CalendarDayEntry?> = List(leadingBlanks) { null } + entries
    val trailingBlanks = (7 - (cells.size % 7)) % 7
    val paddedCells = cells + List(trailingBlanks) { null }
    val rows = paddedCells.chunked(7)

    OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "28-Day Training Rhythm",
                    style = typography.title,
                    color = colors.ink,
                )
                Text(
                    text = "LAST 4 WEEKS",
                    style = typography.monoPill,
                    color = colors.inkMuted,
                )
            }

            // Weekday header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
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

            // Calendar cells
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        week.forEach { cell ->
                            if (cell == null) {
                                Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val (bg, border, fg) = when (cell.status) {
                                    DayStatus.COMPLETED -> Triple(colors.matchaMint, colors.matchaMintLip, colors.onAccentWhite)
                                    DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                        Triple(colors.zCitySkyTint, colors.zCitySky, colors.skyOnTint)
                                    DayStatus.TODAY_PENDING -> Triple(colors.heroGold, colors.borderInk, colors.heroGoldInk)
                                    DayStatus.MISSED -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                                    DayStatus.UPCOMING -> Triple(colors.surfaceTint, colors.borderSoft, colors.inkMuted)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bg)
                                        .border(
                                            width = if (cell.status == DayStatus.TODAY_PENDING) 2.dp else 1.dp,
                                            color = border,
                                            shape = RoundedCornerShape(10.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    when (cell.status) {
                                        DayStatus.COMPLETED -> CheckmarkIcon(tint = fg, size = 14.dp)
                                        DayStatus.REST_PROTECTED, DayStatus.REST_BONUS_COMPLETED ->
                                            PadlockIcon(tint = fg, size = 13.dp)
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

            // Legend Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegendDot(color = colors.matchaMint, label = "Done")
                LegendDot(color = colors.zCitySky, label = "Locked Rest")
                LegendDot(color = colors.heroGold, label = "Today")
                LegendDot(color = colors.borderSoft, label = "Missed")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(text = label, style = typography.label, color = colors.inkMuted)
    }
}

@Composable
private fun MilestoneGridTile(
    milestone: DojoMilestone,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography

    OpmFlatCard(
        modifier = modifier,
        backgroundColor = if (isUnlocked) colors.surface else colors.surfaceTint,
        borderColor = if (isUnlocked) colors.heroGold else colors.borderSoft,
        borderWidth = if (isUnlocked) 2.dp else 1.5.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isUnlocked) colors.heroGold else colors.surface)
                        .border(
                            1.5.dp,
                            if (isUnlocked) colors.borderInk else colors.borderSoft,
                            RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isUnlocked) {
                        SparkleStarIcon(tint = colors.heroGoldInk, size = 18.dp)
                    } else {
                        PadlockIcon(tint = colors.inkMuted, size = 16.dp)
                    }
                }
                OpmPillBadge(
                    text = if (isUnlocked) "EARNED" else "LOCKED",
                    backgroundColor = if (isUnlocked) colors.matchaMintTint else colors.surface,
                    contentColor = if (isUnlocked) colors.mintOnTint else colors.inkMuted,
                )
            }

            Text(
                text = milestone.name,
                style = typography.subtitle,
                color = if (isUnlocked) colors.ink else colors.inkMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = if (isUnlocked) milestone.description else milestone.requirementLabel,
                style = typography.label,
                color = colors.inkMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
