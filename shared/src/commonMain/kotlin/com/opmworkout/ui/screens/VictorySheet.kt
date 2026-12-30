package com.opmworkout.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.opmworkout.data.OpmAppStore
import com.opmworkout.data.VictoryModalState
import com.opmworkout.domain.EffortRating
import com.opmworkout.domain.WorkoutCatalog
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.mascot_hero_pop
import com.opmworkout.ui.components.CheckmarkIcon
import com.opmworkout.ui.components.ConfettiBurstCanvas
import com.opmworkout.ui.components.FlameIcon
import com.opmworkout.ui.components.OpmButtonVariant
import com.opmworkout.ui.components.OpmCoPilotCard
import com.opmworkout.ui.components.OpmFlatCard
import com.opmworkout.ui.components.OpmPillBadge
import com.opmworkout.ui.components.OpmTactileButton
import com.opmworkout.ui.components.SparkleStarIcon
import com.opmworkout.ui.components.TrophyIcon
import com.opmworkout.ui.theme.OpmMotion
import com.opmworkout.ui.theme.OpmTheme
import org.jetbrains.compose.resources.painterResource

@Composable
fun VictorySheetOverlay(
    victory: VictoryModalState,
    store: OpmAppStore,
    modifier: Modifier = Modifier,
) {
    val colors = OpmTheme.colors
    val typography = OpmTheme.typography
    val reduceMotion = OpmTheme.reduceMotion
    val levelSpec = WorkoutCatalog.level(victory.level)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas),
    ) {
        // Flat geometric confetti across top half
        ConfettiBurstCanvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .align(Alignment.TopCenter),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(6.dp))

            // Joyful Mascot Frame
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.heroGoldTint)
                    .border(2.5.dp, colors.borderInk, RoundedCornerShape(28.dp)),
            ) {
                Image(
                    painter = painterResource(Res.drawable.mascot_hero_pop),
                    contentDescription = "Hero celebrating workout completion",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Training Complete!",
                    style = typography.display,
                    color = colors.ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Level ${levelSpec.level} · ${levelSpec.district.name} cleared.",
                    style = typography.body,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                )
            }

            // New Streak & Level Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OpmPillBadge(
                    text = "${victory.newStreak}-DAY STREAK",
                    backgroundColor = colors.streakRedTint,
                    contentColor = colors.redOnTint,
                    borderColor = colors.streakRed,
                    leadingIcon = { tint ->
                        FlameIcon(tint = tint, size = 16.dp, innerTint = colors.heroGold)
                    },
                )
                OpmPillBadge(
                    text = "ALL 5 PILLARS",
                    backgroundColor = colors.matchaMintTint,
                    contentColor = colors.mintOnTint,
                    borderColor = colors.matchaMint,
                    leadingIcon = { tint -> CheckmarkIcon(tint = tint, size = 14.dp) },
                )
            }

            // Newly Unlocked Earned Dojo Milestones (100% Earned!)
            if (victory.newlyEarnedMilestones.isNotEmpty()) {
                OpmFlatCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = colors.heroGoldTint,
                    borderColor = colors.borderInk,
                    borderWidth = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TrophyIcon(tint = colors.ink, size = 20.dp)
                            Text(
                                text = "Earned Dojo Milestone Unlocked!",
                                style = typography.title,
                                color = colors.ink,
                            )
                        }
                        victory.newlyEarnedMilestones.forEach { milestone ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.surface)
                                    .border(1.5.dp, colors.borderSoft, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.heroGold)
                                        .border(1.5.dp, colors.borderInk, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    SparkleStarIcon(tint = colors.heroGoldInk, size = 18.dp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = milestone.name, style = typography.subtitle, color = colors.ink)
                                    Text(text = milestone.description, style = typography.body, color = colors.inkMuted)
                                }
                            }
                        }
                    }
                }
            }

            // 1-Tap Effort Check-In
            OpmFlatCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text(
                            text = "How did today feel?",
                            style = typography.title,
                            color = colors.ink,
                        )
                        Text(
                            text = "1-tap check-in helps your Co-Pilot pace your progression.",
                            style = typography.body,
                            color = colors.inkMuted,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        EffortRating.entries.forEach { rating ->
                            val isSelected = victory.selectedEffort == rating
                            val (tintBg, accentBorder, activeBg, activeFg) = when (rating) {
                                EffortRating.TOO_EASY -> Quadruple(
                                    colors.zCitySkyTint,
                                    colors.zCitySky,
                                    colors.zCitySky,
                                    colors.onAccentWhite,
                                )
                                EffortRating.JUST_RIGHT -> Quadruple(
                                    colors.matchaMintTint,
                                    colors.matchaMint,
                                    colors.matchaMint,
                                    colors.onAccentWhite,
                                )
                                EffortRating.TOUGH -> Quadruple(
                                    colors.pullCoralTint,
                                    colors.pullCoral,
                                    colors.pullCoral,
                                    colors.onAccentWhite,
                                )
                            }
                            val chipShape = RoundedCornerShape(14.dp)
                            val chipInteraction = remember { MutableInteractionSource() }
                            val chipPressed by chipInteraction.collectIsPressedAsState()
                            val chipScale by animateFloatAsState(
                                targetValue = if (chipPressed) 0.93f else 1f,
                                animationSpec = if (reduceMotion) tween(0) else OpmMotion.TabSlide,
                                label = "effortChipScale",
                            )
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) activeBg else tintBg,
                                animationSpec = if (reduceMotion) tween(0) else tween(180),
                                label = "effortChipBg",
                            )
                            val borderCol by animateColorAsState(
                                targetValue = if (isSelected) colors.borderInk else accentBorder,
                                animationSpec = if (reduceMotion) tween(0) else tween(180),
                                label = "effortChipBorder",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .graphicsLayer {
                                        scaleX = chipScale
                                        scaleY = chipScale
                                    }
                                    .clip(chipShape)
                                    .background(bg)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.5.dp,
                                        color = borderCol,
                                        shape = chipShape,
                                    )
                                    .semantics {
                                        role = Role.RadioButton
                                        selected = isSelected
                                    }
                                    .clickable(
                                        interactionSource = chipInteraction,
                                        indication = null,
                                    ) { store.submitEffortRating(rating) }
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = rating.label,
                                    style = typography.bodyBold,
                                    color = if (isSelected) activeFg else colors.ink,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Co-Pilot Level Proposal OR Reassuring Response After Check-In (smooth animateContentSize)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (reduceMotion) Modifier else Modifier.animateContentSize(OpmMotion.CardExpandSpring),
                    ),
            ) {
                AnimatedContent(
                    targetState = Pair(victory.coPilotAfterRating, victory.selectedEffort),
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                    label = "victoryEffortResponse",
                ) { (coPilot, selectedEffort) ->
                    if (coPilot != null) {
                        OpmCoPilotCard(
                            recommendation = coPilot,
                            onAccept = { store.acceptCoPilotLevelChange() },
                            onStay = { store.snoozeCoPilotRecommendation() },
                        )
                    } else if (selectedEffort != null) {
                        val note = when (selectedEffort) {
                            EffortRating.TOO_EASY -> "Logged! Keep stacking clean sessions — Co-Pilot will offer a Level Up once your joints have built a steady base."
                            EffortRating.JUST_RIGHT -> "Sweet spot! Clean form and steady effort is where real hero strength compounds."
                            EffortRating.TOUGH -> "Respect for finishing strong! Hydrate, rest well, and remember you can stay here or adjust level anytime."
                        }
                        OpmFlatCard(
                            modifier = Modifier.fillMaxWidth(),
                            backgroundColor = colors.matchaMintTint,
                            borderColor = colors.matchaMint,
                        ) {
                            Text(
                                text = note,
                                style = typography.body,
                                color = colors.ink,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            OpmTactileButton(
                text = "DONE FOR TODAY",
                onClick = { store.dismissVictoryModal() },
                variant = OpmButtonVariant.PRIMARY,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
)
