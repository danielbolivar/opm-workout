package com.opmworkout.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.opmworkout.data.AppTab
import com.opmworkout.domain.CoPilotRecommendation
import com.opmworkout.domain.CoPilotRecommendationType
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

enum class OpmButtonVariant {
    PRIMARY,    // Hero Gold + Navy ink (NEVER white on gold)
    COMPLETE,   // Matcha Mint + White ink
    COMMIT,     // Streak Red + White ink
    SKY,        // Z-City Sky + White ink
    SECONDARY,  // Surface + Navy/Light ink
}

/**
 * Flat anime-tactile button with a physical 4dp solid darker bottom lip that collapses
 * smoothly downward on press (`interior-press-depth`). Zero blurred drop shadows.
 */
@Composable
fun OpmTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: OpmButtonVariant = OpmButtonVariant.PRIMARY,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    lipDepth: Dp = 4.dp,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    onPressHaptic: (() -> Unit)? = null,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion

    val faceColor = when (variant) {
        OpmButtonVariant.PRIMARY -> colors.heroGold
        OpmButtonVariant.COMPLETE -> colors.matchaMint
        OpmButtonVariant.COMMIT -> colors.streakRed
        OpmButtonVariant.SKY -> colors.zCitySky
        OpmButtonVariant.SECONDARY -> colors.surface
    }.let { if (enabled) it else colors.surfaceTint }

    val lipColor = when (variant) {
        OpmButtonVariant.PRIMARY -> colors.heroGoldLip
        OpmButtonVariant.COMPLETE -> colors.matchaMintLip
        OpmButtonVariant.COMMIT -> colors.streakRedLip
        OpmButtonVariant.SKY -> colors.zCitySkyLip
        OpmButtonVariant.SECONDARY -> colors.secondaryLip
    }.let { if (enabled) it else colors.borderSoft }

    val contentColor = when (variant) {
        OpmButtonVariant.PRIMARY -> colors.heroGoldInk
        OpmButtonVariant.COMPLETE -> colors.onAccentWhite
        OpmButtonVariant.COMMIT -> colors.onAccentWhite
        OpmButtonVariant.SKY -> colors.onAccentWhite
        OpmButtonVariant.SECONDARY -> colors.ink
    }.let { if (enabled) it else colors.inkMuted }

    val outlineColor = when (variant) {
        OpmButtonVariant.SECONDARY -> colors.borderSoft
        else -> if (enabled) colors.borderInk else colors.borderSoft
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) lipDepth else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TactilePress,
        label = "tactileButtonPress",
    )

    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .height(height + lipDepth)
            .semantics { role = Role.Button }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    onPressHaptic?.invoke()
                    onClick()
                },
            ),
    ) {
        // Solid 4dp darker bottom lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(lipColor),
        )
        // Tactile face translating down on press
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = pressOffset)
                .clip(shape)
                .background(faceColor)
                .border(width = 1.5.dp, color = outlineColor, shape = shape)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon(contentColor)
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = typography.title,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    trailingIcon(contentColor)
                }
            }
        }
    }
}

/**
 * 800ms Press-and-Hold Commitment Lock button (Screenrove `interior-long-press`).
 * Sweeps a stepped crimson progress fill left-to-right while held, springs back smoothly
 * on early release or >8dp pointer drift, and pops to 1.045x + fires `onCommit` upon completion.
 */
@Composable
fun OpmHoldCommitButton(
    idleLabel: String,
    holdingLabel: String = "Keep holding to seal...",
    enabled: Boolean = true,
    onProgressTick: () -> Unit = {},
    onCommit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val maxDriftPx = with(density) { 8.dp.toPx() }

    val progress = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    var isHolding by remember { mutableStateOf(false) }
    var hasCommitted by remember { mutableStateOf(false) }

    val lipDepth = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isHolding && enabled) 3.dp else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TactilePress,
        label = "holdPressOffset",
    )

    val shape = RoundedCornerShape(16.dp)
    val baseBg = if (enabled) colors.streakRedTint else colors.surfaceTint
    val baseBorder = if (enabled) colors.streakRed else colors.borderSoft
    val baseLip = if (enabled) colors.streakRedLip else colors.borderSoft

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp + lipDepth)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .semantics {
                role = Role.Button
                contentDescription = idleLabel
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val downPos = down.position
                    hasCommitted = false
                    isHolding = true

                    val holdJob: Job = scope.launch {
                        val totalMs = OpmMotion.HoldCommitDurationMs
                        val steps = 20
                        val stepMs = totalMs / steps
                        var lastTickStep = -1
                        for (i in 1..steps) {
                            delay(stepMs.toLong())
                            val fraction = i.toFloat() / steps.toFloat()
                            progress.snapTo(fraction)
                            if (i % 4 == 0 && i != lastTickStep && i < steps) {
                                lastTickStep = i
                                onProgressTick()
                            }
                        }
                        hasCommitted = true
                        isHolding = false
                        if (!reduceMotion) {
                            scale.animateTo(1.045f, animationSpec = OpmMotion.CelebratePop)
                            scale.animateTo(1.0f, animationSpec = spring(dampingRatio = 0.85f, stiffness = 480f))
                        }
                        onCommit()
                    }

                    // Watch for early release or >8dp pointer drift
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            break
                        }
                        val dx = change.position.x - downPos.x
                        val dy = change.position.y - downPos.y
                        if (hypot(dx, dy) > maxDriftPx) {
                            break
                        }
                    }

                    isHolding = false
                    if (!hasCommitted) {
                        holdJob.cancel()
                        scope.launch {
                            progress.animateTo(
                                targetValue = 0f,
                                animationSpec = if (reduceMotion) tween(0) else spring(
                                    dampingRatio = 0.88f,
                                    stiffness = 520f,
                                ),
                            )
                        }
                    }
                }
            },
    ) {
        // Bottom tactile lip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(baseLip),
        )

        // Button face with stepped left-to-right crimson fill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .background(baseBg)
                .border(width = 2.dp, color = baseBorder, shape = shape),
        ) {
            // Sweeping crimson fill
            val fraction = progress.value.coerceIn(0f, 1f)
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(colors.streakRed),
                )
            }

            // Label & padlock
            val fgColor = when {
                !enabled -> colors.inkMuted
                fraction > 0.48f -> colors.onAccentWhite
                else -> colors.streakRed
            }
            val pct = (fraction * 100).toInt()
            val labelText = if (isHolding && pct > 0) "$holdingLabel $pct%" else idleLabel

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                PadlockIcon(tint = fgColor, size = 20.dp, filled = fraction > 0.85f)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = labelText,
                    style = typography.title,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * STRICTLY ICON-ONLY floating rounded-pill bottom navigation dock with a fluid gliding
 * Hero Gold pill tracking `pagerState.currentPage + pagerState.currentPageOffsetFraction`.
 * Zero text labels anywhere inside! Full accessibility contentDescription + >=48dp touch targets.
 */
@Composable
fun OpmIconDock(
    currentTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    pagerPosition: Float = currentTab.ordinal.toFloat(),
) {
    val colors = OpmTheme.colors
    val reduceMotion = OpmTheme.reduceMotion
    val density = LocalDensity.current

    val itemWidth = 64.dp
    val itemHeight = 48.dp
    val itemSpacing = 8.dp
    val stepPx = with(density) { (itemWidth + itemSpacing).toPx() }

    val effectivePos = if (reduceMotion) {
        currentTab.ordinal.toFloat()
    } else {
        pagerPosition.coerceIn(0f, (AppTab.entries.size - 1).toFloat())
    }
    val transitionFraction = (abs(effectivePos - effectivePos.roundToInt()) * 2f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colors.dockBackground)
            .border(
                width = 2.dp,
                color = colors.dockBorder,
                shape = RoundedCornerShape(999.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Box {
            // Gliding Hero Gold active pill with subtle liquid stretch during horizontal swipe
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(x = (effectivePos * stepPx).roundToInt(), y = 0)
                    }
                    .size(width = itemWidth, height = itemHeight)
                    .graphicsLayer {
                        if (!reduceMotion) {
                            scaleX = 1f + transitionFraction * 0.10f
                            scaleY = 1f - transitionFraction * 0.04f
                        }
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.heroGold),
            )

            // Foreground 3 Icon-Only Touch Targets
            Row(
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DockIconButton(
                    tabIndex = AppTab.DOJO.ordinal,
                    pagerPosition = effectivePos,
                    selected = currentTab == AppTab.DOJO,
                    contentDesc = "Pocket Dojo",
                    reduceMotion = reduceMotion,
                    onClick = { onSelectTab(AppTab.DOJO) },
                ) { tint, isSelected ->
                    HomeDojoIcon(tint = tint, size = 24.dp, filled = isSelected)
                }
                DockIconButton(
                    tabIndex = AppTab.ZCITY.ordinal,
                    pagerPosition = effectivePos,
                    selected = currentTab == AppTab.ZCITY,
                    contentDesc = "Z-City Map and History",
                    reduceMotion = reduceMotion,
                    onClick = { onSelectTab(AppTab.ZCITY) },
                ) { tint, isSelected ->
                    ZCityMapIcon(tint = tint, size = 24.dp, filled = isSelected)
                }
                DockIconButton(
                    tabIndex = AppTab.SETTINGS.ordinal,
                    pagerPosition = effectivePos,
                    selected = currentTab == AppTab.SETTINGS,
                    contentDesc = "Settings",
                    reduceMotion = reduceMotion,
                    onClick = { onSelectTab(AppTab.SETTINGS) },
                ) { tint, isSelected ->
                    SettingsGearIcon(tint = tint, size = 24.dp, filled = isSelected)
                }
            }
        }
    }
}

@Composable
private fun DockIconButton(
    tabIndex: Int,
    pagerPosition: Float,
    selected: Boolean,
    contentDesc: String,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color, Boolean) -> Unit,
) {
    val colors = OpmTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val proximity = (1f - abs(pagerPosition - tabIndex)).coerceIn(0f, 1f)
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.90f
            else -> 0.95f + proximity * 0.06f
        },
        animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
        label = "dockIconScale",
    )
    // Smooth color glide: ALWAYS Navy ink on Hero Gold active pill
    val iconTint = lerp(colors.dockInactiveIcon, colors.heroGoldInk, proximity)

    Box(
        modifier = Modifier
            .size(width = 64.dp, height = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .semantics {
                this.contentDescription = contentDesc
                this.selected = selected
                this.role = Role.Tab
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        icon(iconTint, proximity > 0.5f)
    }
}

/**
 * Framed living anime scene window with crisp flat ink outline and zero blurred shadows.
 */
@Composable
fun OpmSceneWindow(
    drawable: DrawableResource,
    contentDescription: String,
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 2.5.dp,
    borderColor: Color = OpmTheme.colors.borderInk,
    overlayContent: @Composable BoxScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(width = borderWidth, color = borderColor, shape = shape),
    ) {
        Image(
            painter = painterResource(drawable),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        overlayContent()
    }
}

/**
 * Crisp flat container card with zero drop shadow (`shadowElevation = 0.dp`)
 * and tactile press-scale feedback when clickable.
 */
@Composable
fun OpmFlatCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = OpmTheme.colors.surface,
    borderColor: Color = OpmTheme.colors.borderSoft,
    borderWidth: Dp = 1.5.dp,
    shape: Shape = RoundedCornerShape(20.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val reduceMotion = OpmTheme.reduceMotion
    val cardModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.98f else 1f,
            animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
            label = "flatCardPressScale",
        )
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        modifier
    }
    Surface(
        modifier = cardModifier,
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        content()
    }
}

/**
 * High-contrast flat status pill badge.
 * Pass [onClick] to enable crisp tactile press-bounce + button semantics for interactive pills;
 * omit [onClick] for calm read-only status tags.
 */
@Composable
fun OpmPillBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    textStyle: TextStyle = OpmTheme.typography.monoPill,
    leadingIcon: (@Composable (Color) -> Unit)? = null,
    trailingIcon: (@Composable (Color) -> Unit)? = null,
    contentDescription: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val reduceMotion = OpmTheme.reduceMotion
    val shape = RoundedCornerShape(999.dp)

    val interactiveModifier = if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) 0.93f else 1f,
            animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
            label = "pillPressScale",
        )
        val dipOffset by animateDpAsState(
            targetValue = if (isPressed) 1.5.dp else 0.dp,
            animationSpec = if (reduceMotion) tween(0) else OpmMotion.TactilePress,
            label = "pillPressDip",
        )
        Modifier
            .offset(y = dipOffset)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics {
                role = Role.Button
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .then(interactiveModifier)
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (borderColor != null) Modifier.border(1.5.dp, borderColor, shape) else Modifier,
            )
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (leadingIcon != null) {
            leadingIcon(contentColor)
        }
        Text(
            text = text,
            style = textStyle,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            trailingIcon(contentColor)
        }
    }
}

/**
 * Sliding pill segmented toggle (`interior-tabs`) with smooth Hero Gold gliding indicator
 * and optional tap-origin reporting for Circular-Reveal Theme Transitions.
 */
@Composable
fun <T> OpmSegmentedToggle(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    onSelectWithOrigin: ((T, Offset) -> Unit)? = null,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val shape = RoundedCornerShape(999.dp)
    val selectedIndex = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)

    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.86f, stiffness = 480f),
        label = "segmentedSlideIndex",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceTint)
            .border(1.5.dp, colors.borderSoft, shape)
            .padding(4.dp),
    ) {
        val count = options.size.coerceAtLeast(1)
        val spacing = 4.dp
        val totalSpacing = spacing * (count - 1)
        val segmentWidth = (maxWidth - totalSpacing) / count
        val density = LocalDensity.current
        val stepPx = with(density) { (segmentWidth + spacing).toPx() }

        // Smooth gliding Hero Gold active pill
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(x = (animatedIndex * stepPx).roundToInt(), y = 0)
                }
                .width(segmentWidth)
                .height(42.dp)
                .clip(shape)
                .background(colors.heroGold)
                .border(1.5.dp, colors.borderInk, shape),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing),
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                var optionCenter by remember { mutableStateOf(Offset.Unspecified) }
                val fg by animateColorAsState(
                    targetValue = if (isSelected) colors.heroGoldInk else colors.inkMuted,
                    animationSpec = if (reduceMotion) tween(0) else tween(160),
                    label = "segFg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .onGloballyPositioned { coords ->
                            optionCenter = coords.boundsInRoot().center
                        }
                        .clip(shape)
                        .semantics {
                            this.selected = isSelected
                            this.role = Role.Tab
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (onSelectWithOrigin != null) {
                                onSelectWithOrigin(value, optionCenter)
                            } else {
                                onSelect(value)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = typography.bodyBold,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Cheerful Co-Pilot Level Suggestion card where the user ALWAYS decides.
 */
@Composable
fun OpmCoPilotCard(
    recommendation: CoPilotRecommendation,
    onAccept: () -> Unit,
    onStay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val isRecovery = recommendation.type == CoPilotRecommendationType.RECOVERY_STEP_DOWN

    val tintBg = if (isRecovery) colors.matchaMintTint else colors.heroGoldTint
    val accentColor = if (isRecovery) colors.matchaMint else colors.heroGold
    val borderColor = if (isRecovery) colors.matchaMint else colors.borderInk
    val primaryLabel = if (isRecovery) {
        "Step to Level ${recommendation.suggestedLevel}"
    } else {
        "Level Up → L${recommendation.suggestedLevel}"
    }

    OpmFlatCard(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
            ),
        backgroundColor = tintBg,
        borderColor = borderColor,
        borderWidth = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                        .border(1.5.dp, colors.borderInk, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isRecovery) {
                        TeaCupIcon(tint = colors.onAccentWhite, size = 18.dp)
                    } else {
                        SparkleStarIcon(tint = colors.heroGoldInk, size = 18.dp)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recommendation.title,
                        style = typography.title,
                        color = colors.ink,
                    )
                    Text(
                        text = "CO-PILOT · YOU DECIDE",
                        style = typography.monoPill,
                        color = colors.inkMuted,
                    )
                }
            }

            Text(
                text = recommendation.reason,
                style = typography.body,
                color = colors.ink,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OpmTactileButton(
                    text = primaryLabel,
                    onClick = onAccept,
                    variant = if (isRecovery) OpmButtonVariant.COMPLETE else OpmButtonVariant.PRIMARY,
                    height = 46.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier.weight(1.35f),
                )
                OpmTactileButton(
                    text = "Stay",
                    onClick = onStay,
                    variant = OpmButtonVariant.SECONDARY,
                    height = 46.dp,
                    lipDepth = 3.dp,
                    modifier = Modifier.weight(0.75f),
                )
            }
        }
    }
}

/**
 * Flat geometric multi-color confetti animation for the Victory Celebration.
 */
@Composable
fun ConfettiBurstCanvas(
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val reduceMotion = OpmTheme.reduceMotion
    val palette = remember(colors) {
        listOf(
            colors.heroGold,
            colors.streakRed,
            colors.matchaMint,
            colors.zCitySky,
            colors.pullCoral,
        )
    }

    val particles = remember {
        List(28) { idx ->
            val seed = (idx * 37 + 13) % 100
            ConfettiPiece(
                xFrac = ((idx * 19 + 7) % 94 + 3) / 100f,
                phase = (seed / 100f),
                speed = 0.65f + (idx % 5) * 0.14f,
                sizeDp = 7f + (idx % 4) * 2.5f,
                shapeKind = idx % 3,
                colorIndex = idx % 5,
                spinOffset = (idx * 41f) % 360f,
            )
        }
    }

    val phaseProgress = if (reduceMotion) {
        0.35f
    } else {
        val transition = rememberInfiniteTransition(label = "victoryConfetti")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "confettiFall",
        )
        animated
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        particles.forEach { piece ->
            val t = (piece.phase + phaseProgress * piece.speed) % 1f
            val y = -20f + t * (h + 40f)
            val sway = sin((t * 2f * PI + piece.phase * 6f)).toFloat() * 14f
            val x = (piece.xFrac * w + sway).coerceIn(8f, w - 8f)
            val pxSize = piece.sizeDp * density
            val alpha = when {
                t < 0.1f -> t / 0.1f
                t > 0.85f -> (1f - t) / 0.15f
                else -> 0.92f
            }.coerceIn(0f, 1f)
            val pieceColor = palette[piece.colorIndex].copy(alpha = alpha)
            val rotation = piece.spinOffset + t * 360f

            rotate(degrees = rotation, pivot = Offset(x, y)) {
                when (piece.shapeKind) {
                    0 -> drawRect(
                        color = pieceColor,
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * 0.3f),
                        size = Size(pxSize, pxSize * 0.55f),
                    )
                    1 -> drawCircle(
                        color = pieceColor,
                        radius = pxSize * 0.38f,
                        center = Offset(x, y),
                    )
                    else -> {
                        val diamond = Path().apply {
                            moveTo(x, y - pxSize * 0.55f)
                            lineTo(x + pxSize * 0.45f, y)
                            lineTo(x, y + pxSize * 0.55f)
                            lineTo(x - pxSize * 0.45f, y)
                            close()
                        }
                        drawPath(diamond, color = pieceColor)
                    }
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xFrac: Float,
    val phase: Float,
    val speed: Float,
    val sizeDp: Float,
    val shapeKind: Int,
    val colorIndex: Int,
    val spinOffset: Float,
)

/**
 * Floating crisp toast pill for transient status and lock-enforcement feedback.
 */
@Composable
fun OpmToastBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.dockBackground)
            .border(2.dp, colors.heroGold, shape)
            .clickable(onClick = onDismiss)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SparkleStarIcon(tint = colors.heroGold, size = 18.dp)
        Text(
            text = message,
            style = typography.bodyBold,
            color = Color(0xFFF7F9FF),
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}
