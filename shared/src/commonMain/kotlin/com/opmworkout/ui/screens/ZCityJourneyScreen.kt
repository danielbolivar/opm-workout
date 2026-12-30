package com.opmworkout.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.OpmUiState
import com.opmworkout.domain.WorkoutLevel
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.mascot_hero_pop
import com.opmworkout.shared.resources.scene_zcity_riverside
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.ChevronRightIcon
import com.opmworkout.ui.components.FlameIcon
import com.opmworkout.ui.components.OpmCoPilotCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import org.jetbrains.compose.resources.painterResource

private val ROAD_ROW_HEIGHT: Dp = 104.dp
private val ROAD_VERTICAL_PAD: Dp = 20.dp

private data class NextUpgradeProgress(
    val title: String,
    val subtitle: String,
    val fraction: Float,
)

/**
 * Z-City Journey (`P1-A`: Wide Ribbon Road + Tactile Stepping Stones + Next Dojo Upgrade Ring).
 * Zero stacked boxes — open edge-to-edge panorama melting seamlessly into Warm Tatami / Midnight Z-City.
 */
@Composable
fun ZCityJourneyScreen(
    state: OpmUiState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
    onOpenStreakSheet: () -> Unit = {},
    onOpenDojoCalendarSheet: () -> Unit = {},
    onOpenDistrictDetailSheet: (WorkoutLevel) -> Unit = {},
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val currentLevel = state.currentLevelSpec
    val nextUpgrade = remember(state) { computeNextUpgradeProgress(state) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState()),
    ) {
        // 1. Open Edge-to-Edge Z-City Panorama (164.dp) with smooth bottom fade into canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(164.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.scene_zcity_riverside),
                contentDescription = "Z-City 10-District Riverside panorama",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Smooth bottom gradient fade (Transparent -> colors.canvas) for zero box borders
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.42f to Color.Transparent,
                            0.74f to colors.canvas.copy(alpha = 0.78f),
                            1.0f to colors.canvas,
                        ),
                    ),
            )

            // Bottom-left District Identity + Bottom-right Clickable Streak Pill
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LEVEL ${currentLevel.level} · ${currentLevel.heroRank.uppercase()}",
                        style = typography.monoPill,
                        color = colors.skyOnTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = currentLevel.district.name,
                        style = typography.headline,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OpmPillBadge(
                    text = "${state.streak.currentStreak}d",
                    backgroundColor = colors.streakRedTint,
                    contentColor = colors.redOnTint,
                    borderColor = colors.streakRed.copy(alpha = 0.75f),
                    leadingIcon = { tint ->
                        FlameIcon(tint = tint, size = 14.dp, innerTint = colors.heroGold)
                    },
                    contentDescription = "${state.streak.currentStreak} day streak. Open Streak details",
                    onClick = {
                        store.triggerLightTick()
                        onOpenStreakSheet()
                    },
                )
            }
        }

        // 2. Borderless Next Dojo Upgrade Ring Strip separated by thin 1.dp hairlines
        HorizontalDivider(
            color = colors.borderSoft.copy(alpha = 0.75f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        NextDojoUpgradeStrip(
            upgrade = nextUpgrade,
            onClick = {
                store.triggerLightTick()
                onOpenDojoCalendarSheet()
            },
        )

        HorizontalDivider(
            color = colors.borderSoft.copy(alpha = 0.75f),
            thickness = 1.dp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        // Optional Co-Pilot Nudge (if active)
        state.coPilotRecommendation?.let { rec ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            ) {
                OpmCoPilotCard(
                    recommendation = rec,
                    onAccept = { store.acceptCoPilotLevelChange() },
                    onStay = { store.snoozeCoPilotRecommendation() },
                )
            }
        }

        // 3. The P1-A Wide Ribbon Road (L1 -> L10) with Alternating Tactile Stepping Stones
        ZCityRibbonRoad(
            levels = state.allLevels,
            currentLevel = currentLevel.level,
            useMiles = state.preferences.useMiles,
            onTapDistrict = { level ->
                store.triggerLightTick()
                onOpenDistrictDetailSheet(level)
            },
        )

        // Clear floating bottom dock comfortably
        Spacer(Modifier.height(112.dp))
    }
}

@Composable
private fun NextDojoUpgradeStrip(
    upgrade: NextUpgradeProgress,
    onClick: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    val animatedFraction by animateFloatAsState(
        targetValue = upgrade.fraction.coerceIn(0f, 1f),
        animationSpec = if (reduceMotion) tween(0) else tween(520, easing = FastOutSlowInEasing),
        label = "nextUpgradeRingArc",
    )

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
        label = "upgradeStripPress",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.Button
                contentDescription = "${upgrade.title}. ${upgrade.subtitle}"
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 46.dp Animated Circular Progress Ring
        Box(
            modifier = Modifier.size(46.dp),
            contentAlignment = Alignment.Center,
        ) {
            val ringAccent = if (upgrade.fraction >= 1f) colors.matchaMint else colors.heroGold
            val trackColor = colors.borderSoft
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 4.5.dp.toPx()
                val pad = strokePx / 2f
                val arcSize = Size(size.width - strokePx, size.height - strokePx)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                if (animatedFraction > 0.005f) {
                    drawArc(
                        color = ringAccent,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
            Text(
                text = "${(upgrade.fraction * 100).toInt()}%",
                style = typography.monoPill,
                color = colors.ink,
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = upgrade.title,
                style = typography.subtitle,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = upgrade.subtitle,
                style = typography.label,
                color = colors.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        ChevronRightIcon(tint = colors.inkMuted, size = 18.dp)
    }
}

@Composable
private fun ZCityRibbonRoad(
    levels: List<WorkoutLevel>,
    currentLevel: Int,
    useMiles: Boolean,
    onTapDistrict: (WorkoutLevel) -> Unit,
) {
    val colors = OpmTheme.colors
    val roadBaseColor = if (colors.isDark) Color(0xFF212947) else Color(0xFFEDE7D9)
    val roadBorderColor = if (colors.isDark) Color(0xFF344068) else Color(0xFFDAD2BE)
    val guideColor = colors.inkMuted.copy(alpha = if (colors.isDark) 0.42f else 0.36f)
    val progressMint = colors.matchaMint

    val activeIndex = levels.indexOfFirst { it.level == currentLevel }.coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        // Background Canvas: Continuous velvety 18.dp wide curved S-ribbon road
        Canvas(
            modifier = Modifier
                .matchParentSize(),
        ) {
            if (levels.size < 2) return@Canvas
            val rowH = ROAD_ROW_HEIGHT.toPx()
            val topPad = ROAD_VERTICAL_PAD.toPx()
            val leftX = size.width * 0.25f
            val rightX = size.width * 0.75f

            val points = levels.indices.map { idx ->
                val cx = if (idx % 2 == 0) leftX else rightX
                val cy = topPad + idx * rowH + rowH * 0.5f
                Offset(cx, cy)
            }

            fun buildCurvePath(startIdx: Int, endIdx: Int): Path {
                val p = Path()
                if (endIdx <= startIdx) return p
                p.moveTo(points[startIdx].x, points[startIdx].y)
                for (i in startIdx until endIdx) {
                    val a = points[i]
                    val b = points[i + 1]
                    val ctrlOffset = rowH * 0.54f
                    p.cubicTo(
                        a.x,
                        a.y + ctrlOffset,
                        b.x,
                        b.y - ctrlOffset,
                        b.x,
                        b.y,
                    )
                }
                return p
            }

            val fullPath = buildCurvePath(0, points.lastIndex)

            // Subtle outer road rim for crisp anime silhouette
            drawPath(
                path = fullPath,
                color = roadBorderColor,
                style = Stroke(
                    width = 22.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Velvety 18.dp wide curved ribbon road
            drawPath(
                path = fullPath,
                color = roadBaseColor,
                style = Stroke(
                    width = 18.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            // Subtle 4.dp dashed guide line for upcoming districts
            if (activeIndex < points.lastIndex) {
                val upcomingPath = buildCurvePath(activeIndex, points.lastIndex)
                drawPath(
                    path = upcomingPath,
                    color = guideColor,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(8.dp.toPx(), 9.dp.toPx()),
                        ),
                    ),
                )
            }

            // Solid 6.dp Matcha Mint inner progress ribbon from L1 up to currentLevel
            if (activeIndex > 0) {
                val completedPath = buildCurvePath(0, activeIndex)
                drawPath(
                    path = completedPath,
                    color = progressMint,
                    style = Stroke(
                        width = 6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }

        // Foreground 10 Alternating Stepping-Stone Rows
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = ROAD_VERTICAL_PAD),
        ) {
            levels.forEachIndexed { index, level ->
                RibbonDistrictRow(
                    level = level,
                    isLeftStone = index % 2 == 0,
                    isCompleted = level.level < currentLevel,
                    isCurrent = level.level == currentLevel,
                    useMiles = useMiles,
                    onClick = { onTapDistrict(level) },
                )
            }
        }
    }
}

@Composable
private fun RibbonDistrictRow(
    level: WorkoutLevel,
    isLeftStone: Boolean,
    isCompleted: Boolean,
    isCurrent: Boolean,
    useMiles: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val formattedDist = level.cardio.formatDistance(useMiles).replace(" ", "\u00A0")

    val statusTag = when {
        isCurrent -> "CURRENT · ${level.district.zoneCode}"
        isCompleted -> "CLEARED · ${level.district.zoneCode}"
        else -> "${level.district.zoneCode} · ${level.heroRank}"
    }
    val statusColor = when {
        isCurrent -> colors.skyOnTint
        isCompleted -> colors.mintOnTint
        else -> colors.inkMuted
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(ROAD_ROW_HEIGHT),
    ) {
        val totalW = maxWidth
        val stoneCenterX = if (isLeftStone) totalW * 0.25f else totalW * 0.75f
        val stoneOuterBoxSize = if (isCurrent) 80.dp else 60.dp

        // Borderless Editorial Text Label positioned strictly opposite the stone so it NEVER overlaps the road
        val labelHorizontalInset = 20.dp
        val stoneClearance = 44.dp
        val labelStartX = if (isLeftStone) stoneCenterX + stoneClearance else labelHorizontalInset
        val labelWidth = if (isLeftStone) {
            (totalW - labelStartX - labelHorizontalInset).coerceAtLeast(80.dp)
        } else {
            (stoneCenterX - stoneClearance - labelHorizontalInset).coerceAtLeast(80.dp)
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = labelStartX)
                .width(labelWidth)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
                .padding(vertical = 8.dp),
            horizontalAlignment = if (isLeftStone) Alignment.Start else Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = statusTag,
                style = typography.monoPill,
                color = statusColor,
                textAlign = if (isLeftStone) TextAlign.Start else TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = level.district.name,
                style = if (isCurrent) typography.title else typography.subtitle,
                color = if (isCurrent || isCompleted) colors.ink else colors.ink.copy(alpha = 0.72f),
                textAlign = if (isLeftStone) TextAlign.Start else TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "L${level.level} · ${level.push.targetReps} reps · $formattedDist",
                style = typography.monoPill,
                color = colors.inkMuted,
                textAlign = if (isLeftStone) TextAlign.Start else TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Tactile Circular Stepping Stone centered strictly on stoneCenterX
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = stoneCenterX - stoneOuterBoxSize / 2)
                .size(stoneOuterBoxSize),
            contentAlignment = Alignment.Center,
        ) {
            TactileSteppingStone(
                levelNumber = level.level,
                districtName = level.district.name,
                isCompleted = isCompleted,
                isCurrent = isCurrent,
                onClick = onClick,
            )
        }
    }
}

@Composable
private fun TactileSteppingStone(
    levelNumber: Int,
    districtName: String,
    isCompleted: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    val discSize = if (isCurrent) 58.dp else 48.dp
    val lipDepth = when {
        isCurrent -> 5.dp
        isCompleted -> 4.dp
        else -> 3.dp
    }

    val faceColor = when {
        isCurrent -> colors.heroGold
        isCompleted -> colors.matchaMint
        else -> colors.surface
    }
    val lipColor = when {
        isCurrent -> Color(0xFFC49600)
        isCompleted -> Color(0xFF148A5A)
        else -> colors.secondaryLip
    }
    val borderColor = when {
        isCurrent -> colors.borderInk
        isCompleted -> Color(0xFF148A5A)
        else -> colors.borderSoft
    }

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) lipDepth else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TactilePress,
        label = "stonePressOffset",
    )

    val haloScale = if (isCurrent && !reduceMotion) {
        val infinite = rememberInfiniteTransition(label = "activeStoneHalo")
        val pulse by infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(1700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "activeStoneHaloScale",
        )
        pulse
    } else {
        1.0f
    }

    Box(
        modifier = Modifier
            .size(if (isCurrent) 78.dp else 56.dp)
            .semantics {
                role = Role.Button
                contentDescription = "Level $levelNumber $districtName. Open district details"
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle ambient concentric halo ring around active stone
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                    }
                    .clip(CircleShape)
                    .background(colors.heroGold.copy(alpha = if (colors.isDark) 0.18f else 0.24f))
                    .border(
                        width = 1.5.dp,
                        color = colors.heroGold.copy(alpha = 0.52f),
                        shape = CircleShape,
                    ),
            )
        }

        // Tactile disc + physical darker bottom lip
        Box(
            modifier = Modifier
                .width(discSize)
                .height(discSize + lipDepth),
        ) {
            // Solid darker bottom lip
            Box(
                modifier = Modifier
                    .size(discSize)
                    .align(Alignment.BottomCenter)
                    .clip(CircleShape)
                    .background(lipColor),
            )

            // Raised stone face collapsing down on press
            Box(
                modifier = Modifier
                    .size(discSize)
                    .offset(y = pressOffset)
                    .clip(CircleShape)
                    .background(faceColor)
                    .border(width = 2.dp, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    isCompleted -> CheckmarkIcon(tint = colors.onAccentWhite, size = 21.dp)
                    isCurrent -> Text(
                        text = "L$levelNumber",
                        style = typography.monoTitle,
                        color = colors.heroGoldInk,
                    )
                    else -> Text(
                        text = "L$levelNumber",
                        style = typography.monoPill,
                        color = colors.inkMuted,
                    )
                }
            }
        }

        // Cute 28.dp circular mascot badge perched cleanly on upper-right edge of active stone
        if (isCurrent) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 2.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(2.dp, colors.borderInk, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.mascot_hero_pop),
                    contentDescription = "Active hero position",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

private fun computeNextUpgradeProgress(state: OpmUiState): NextUpgradeProgress {
    val unlockedIds = state.unlockedMilestones.map { it.id }.toSet()
    val nextMilestone = state.allMilestones.firstOrNull { it.id !in unlockedIds }
        ?: return NextUpgradeProgress(
            title = "All ${state.allMilestones.size} Dojo Upgrades Earned!",
            subtitle = "Sanctuary complete · View Calendar ›",
            fraction = 1f,
        )

    val workouts = state.streak.totalWorkoutsCompleted
    val bestStreak = state.streak.longestStreak
    val highestLevel = maxOf(state.preferences.highestLevelReached, state.currentLevelSpec.level)
    val restProtected = state.streak.totalRestDaysProtected

    val (current, target, unitSingular, unitPlural) = when (nextMilestone.id) {
        "tatami_mat" -> Quad(workouts, 1, "workout", "workouts")
        "red_running_shoes" -> Quad(bestStreak, 3, "streak day", "streak days")
        "pullup_bar" -> Quad(highestLevel, 2, "level", "levels")
        "matcha_tea_set" -> Quad(restProtected, 2, "rest day", "rest days")
        "golden_streak_trophy" -> Quad(bestStreak, 7, "streak day", "streak days")
        "dojo_spirit_towel" -> Quad(workouts, 10, "workout", "workouts")
        "hero_cape_rack" -> Quad(highestLevel, 5, "level", "levels")
        "sunset_lantern" -> Quad(bestStreak, 14, "streak day", "streak days")
        "hero_plaza_banner" -> Quad(highestLevel, 8, "level", "levels")
        "limit_breaker_scroll" -> Quad(highestLevel, 10, "level", "levels")
        else -> Quad(state.unlockedMilestones.size, state.allMilestones.size.coerceAtLeast(1), "step", "steps")
    }

    val fraction = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val remaining = (target - current).coerceAtLeast(1)
    val awayLabel = if (unitSingular == "level") {
        "Reach Level $target"
    } else {
        "$remaining ${if (remaining == 1) unitSingular else unitPlural} away"
    }

    return NextUpgradeProgress(
        title = "Next Dojo Upgrade: ${nextMilestone.name}",
        subtitle = "$awayLabel · View Calendar",
        fraction = fraction,
    )
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
