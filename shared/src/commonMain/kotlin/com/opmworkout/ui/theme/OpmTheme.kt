package com.opmworkout.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opmworkout.domain.PillarType
import com.opmworkout.domain.ThemeMode
import com.opmworkout.platform.PlatformSystemBarsEffect
import com.opmworkout.shared.resources.Res
import com.opmworkout.shared.resources.jetbrains_mono_bold
import com.opmworkout.shared.resources.mplus_rounded_bold
import com.opmworkout.shared.resources.mplus_rounded_extrabold
import com.opmworkout.shared.resources.mplus_rounded_medium
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.Font
import kotlin.math.hypot
import kotlin.math.max

@Immutable
data class OpmColorTokens(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceTint: Color,
    val borderInk: Color,
    val borderSoft: Color,
    val ink: Color,
    val inkMuted: Color,
    val heroGold: Color,
    val heroGoldLip: Color,
    val heroGoldInk: Color,
    val heroGoldTint: Color,
    val streakRed: Color,
    val streakRedLip: Color,
    val streakRedTint: Color,
    val matchaMint: Color,
    val matchaMintLip: Color,
    val matchaMintTint: Color,
    val zCitySky: Color,
    val zCitySkyLip: Color,
    val zCitySkyTint: Color,
    val skyOnTint: Color,
    val mintOnTint: Color,
    val redOnTint: Color,
    val pullCoral: Color,
    val pullCoralLip: Color,
    val pullCoralTint: Color,
    val secondaryLip: Color,
    val dockBackground: Color,
    val dockBorder: Color,
    val dockInactiveIcon: Color,
    val onAccentWhite: Color,
    val sceneOverlayDark: Color,
)

val LightOpmColors = OpmColorTokens(
    isDark = false,
    canvas = Color(0xFFFFFDF8),          // Warm Tatami
    surface = Color(0xFFFFFFFF),         // Porcelain White
    surfaceTint = Color(0xFFF6F3EC),     // Soft Tatami Tint
    borderInk = Color(0xFF182038),       // Anime Navy Ink
    borderSoft = Color(0xFFE6E0D0),      // Soft Divider Border
    ink = Color(0xFF182038),             // Anime Navy Ink
    inkMuted = Color(0xFF626A85),        // Muted Slate
    heroGold = Color(0xFFFFCE2B),
    heroGoldLip = Color(0xFFD4A100),
    heroGoldInk = Color(0xFF182038),     // ALWAYS dark ink on Hero Gold
    heroGoldTint = Color(0xFFFFF7D6),
    streakRed = Color(0xFFFF4757),
    streakRedLip = Color(0xFFC92A3A),
    streakRedTint = Color(0xFFFFEBEF),
    matchaMint = Color(0xFF22C984),
    matchaMintLip = Color(0xFF179A63),
    matchaMintTint = Color(0xFFE4FAF0),
    zCitySky = Color(0xFF38B6FF),
    zCitySkyLip = Color(0xFF1B8CD8),
    zCitySkyTint = Color(0xFFE8F7FF),
    skyOnTint = Color(0xFF0E6EB8),
    mintOnTint = Color(0xFF107A4E),
    redOnTint = Color(0xFFD62839),
    pullCoral = Color(0xFFFF8A3D),
    pullCoralLip = Color(0xFFD4651D),
    pullCoralTint = Color(0xFFFFF1E6),
    secondaryLip = Color(0xFFD8D1BE),
    dockBackground = Color(0xFF182038),
    dockBorder = Color(0xFF182038),
    dockInactiveIcon = Color(0xFFC2CBE2),
    onAccentWhite = Color(0xFFFFFFFF),
    sceneOverlayDark = Color(0xE0182038),
)

val DarkOpmColors = OpmColorTokens(
    isDark = true,
    canvas = Color(0xFF121629),          // Midnight Z-City Deep Navy
    surface = Color(0xFF1B213B),         // Midnight Surface
    surfaceTint = Color(0xFF242C4D),     // Midnight Elevated
    borderInk = Color(0xFF39436B),       // Midnight Border
    borderSoft = Color(0xFF39436B),
    ink = Color(0xFFF7F9FF),             // Midnight Ink
    inkMuted = Color(0xFF9BA4C4),        // Muted Midnight
    heroGold = Color(0xFFFFCE2B),
    heroGoldLip = Color(0xFFD4A100),
    heroGoldInk = Color(0xFF182038),     // ALWAYS dark ink on Hero Gold
    heroGoldTint = Color(0xFF3A3114),
    streakRed = Color(0xFFFF4757),
    streakRedLip = Color(0xFFC92A3A),
    streakRedTint = Color(0xFF381E2B),
    matchaMint = Color(0xFF22C984),
    matchaMintLip = Color(0xFF179A63),
    matchaMintTint = Color(0xFF16332D),
    zCitySky = Color(0xFF38B6FF),
    zCitySkyLip = Color(0xFF1B8CD8),
    zCitySkyTint = Color(0xFF182E45),
    skyOnTint = Color(0xFF66C9FF),
    mintOnTint = Color(0xFF4BE09F),
    redOnTint = Color(0xFFFF7A85),
    pullCoral = Color(0xFFFF8A3D),
    pullCoralLip = Color(0xFFD4651D),
    pullCoralTint = Color(0xFF3A2820),
    secondaryLip = Color(0xFF0E1222),
    dockBackground = Color(0xFF242C4D),
    dockBorder = Color(0xFF39436B),
    dockInactiveIcon = Color(0xFF9BA4C4),
    onAccentWhite = Color(0xFFFFFFFF),
    sceneOverlayDark = Color(0xEB121629),
)

@Immutable
data class OpmTypographyTokens(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val subtitle: TextStyle,
    val body: TextStyle,
    val bodyBold: TextStyle,
    val label: TextStyle,
    val monoHero: TextStyle,
    val monoHeadline: TextStyle,
    val monoTitle: TextStyle,
    val monoPill: TextStyle,
)

object OpmMotion {
    val TactilePress = spring<Dp>(dampingRatio = 0.95f, stiffness = 520f)
    val CelebratePop = spring<Float>(dampingRatio = 0.62f, stiffness = 640f)
    val TabSlide = spring<Float>(dampingRatio = 1.0f, stiffness = 620f)
    val PagerSpring = spring<Float>(dampingRatio = 0.88f, stiffness = 420f)
    val SheetSpring = spring<IntOffset>(dampingRatio = 0.82f, stiffness = 420f)
    val CardExpandSpring = spring<IntSize>(dampingRatio = 0.85f, stiffness = 420f)
    val DigitRoll = spring<Float>(dampingRatio = 0.92f, stiffness = 280f)
    const val SheetEnterMs = 260
    const val SheetExitMs = 180
    const val MicroFeedbackMs = 120
    const val ThemeColorMs = 360
    const val ThemeWaveMs = 480
    const val HoldCommitDurationMs = 800
}

val LocalOpmColors = compositionLocalOf { LightOpmColors }
val LocalOpmTypography = staticCompositionLocalOf { defaultOpmTypography(FontFamily.SansSerif, FontFamily.Monospace) }
val LocalReduceMotion = staticCompositionLocalOf { false }

object OpmTheme {
    val colors: OpmColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalOpmColors.current

    val typography: OpmTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalOpmTypography.current

    val reduceMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReduceMotion.current
}

fun OpmColorTokens.pillarAccent(pillar: PillarType): Color = when (pillar) {
    PillarType.PUSH -> heroGold
    PillarType.PULL -> pullCoral
    PillarType.CORE -> streakRed
    PillarType.LEGS -> if (isDark) Color(0xFF7B93FF) else Color(0xFF182038)
    PillarType.CARDIO -> zCitySky
}

fun OpmColorTokens.pillarTint(pillar: PillarType): Color = when (pillar) {
    PillarType.PUSH -> heroGoldTint
    PillarType.PULL -> pullCoralTint
    PillarType.CORE -> streakRedTint
    PillarType.LEGS -> if (isDark) Color(0xFF232C52) else Color(0xFFECEFF8)
    PillarType.CARDIO -> zCitySkyTint
}

fun OpmColorTokens.pillarIconOnAccent(pillar: PillarType): Color = when (pillar) {
    PillarType.PUSH -> heroGoldInk
    PillarType.PULL -> onAccentWhite
    PillarType.CORE -> onAccentWhite
    PillarType.LEGS -> if (isDark) Color(0xFF121629) else onAccentWhite
    PillarType.CARDIO -> onAccentWhite
}

private fun defaultOpmTypography(
    roundedFamily: FontFamily,
    monoFamily: FontFamily,
): OpmTypographyTokens = OpmTypographyTokens(
    display = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.5).sp,
    ),
    headline = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.25).sp,
    ),
    title = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    ),
    subtitle = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    body = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
    ),
    bodyBold = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
    ),
    label = TextStyle(
        fontFamily = roundedFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.25.sp,
    ),
    monoHero = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        lineHeight = 54.sp,
        letterSpacing = (-1.2).sp,
        fontFeatureSettings = "tnum",
    ),
    monoHeadline = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
    ),
    monoTitle = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    ),
    monoPill = TextStyle(
        fontFamily = monoFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
private fun animateThemeColor(
    targetValue: Color,
    reduceMotion: Boolean,
    label: String,
): Color {
    if (reduceMotion) return targetValue
    val animated by animateColorAsState(
        targetValue = targetValue,
        animationSpec = tween(
            durationMillis = OpmMotion.ThemeColorMs,
            easing = FastOutSlowInEasing,
        ),
        label = label,
    )
    return animated
}

@Composable
private fun animateOpmColorTokens(
    target: OpmColorTokens,
    reduceMotion: Boolean,
): OpmColorTokens {
    if (reduceMotion) return target
    return OpmColorTokens(
        isDark = target.isDark,
        canvas = animateThemeColor(target.canvas, false, "theme_canvas"),
        surface = animateThemeColor(target.surface, false, "theme_surface"),
        surfaceTint = animateThemeColor(target.surfaceTint, false, "theme_surfaceTint"),
        borderInk = animateThemeColor(target.borderInk, false, "theme_borderInk"),
        borderSoft = animateThemeColor(target.borderSoft, false, "theme_borderSoft"),
        ink = animateThemeColor(target.ink, false, "theme_ink"),
        inkMuted = animateThemeColor(target.inkMuted, false, "theme_inkMuted"),
        heroGold = animateThemeColor(target.heroGold, false, "theme_heroGold"),
        heroGoldLip = animateThemeColor(target.heroGoldLip, false, "theme_heroGoldLip"),
        heroGoldInk = animateThemeColor(target.heroGoldInk, false, "theme_heroGoldInk"),
        heroGoldTint = animateThemeColor(target.heroGoldTint, false, "theme_heroGoldTint"),
        streakRed = animateThemeColor(target.streakRed, false, "theme_streakRed"),
        streakRedLip = animateThemeColor(target.streakRedLip, false, "theme_streakRedLip"),
        streakRedTint = animateThemeColor(target.streakRedTint, false, "theme_streakRedTint"),
        matchaMint = animateThemeColor(target.matchaMint, false, "theme_matchaMint"),
        matchaMintLip = animateThemeColor(target.matchaMintLip, false, "theme_matchaMintLip"),
        matchaMintTint = animateThemeColor(target.matchaMintTint, false, "theme_matchaMintTint"),
        zCitySky = animateThemeColor(target.zCitySky, false, "theme_zCitySky"),
        zCitySkyLip = animateThemeColor(target.zCitySkyLip, false, "theme_zCitySkyLip"),
        zCitySkyTint = animateThemeColor(target.zCitySkyTint, false, "theme_zCitySkyTint"),
        skyOnTint = animateThemeColor(target.skyOnTint, false, "theme_skyOnTint"),
        mintOnTint = animateThemeColor(target.mintOnTint, false, "theme_mintOnTint"),
        redOnTint = animateThemeColor(target.redOnTint, false, "theme_redOnTint"),
        pullCoral = animateThemeColor(target.pullCoral, false, "theme_pullCoral"),
        pullCoralLip = animateThemeColor(target.pullCoralLip, false, "theme_pullCoralLip"),
        pullCoralTint = animateThemeColor(target.pullCoralTint, false, "theme_pullCoralTint"),
        secondaryLip = animateThemeColor(target.secondaryLip, false, "theme_secondaryLip"),
        dockBackground = animateThemeColor(target.dockBackground, false, "theme_dockBackground"),
        dockBorder = animateThemeColor(target.dockBorder, false, "theme_dockBorder"),
        dockInactiveIcon = animateThemeColor(target.dockInactiveIcon, false, "theme_dockInactiveIcon"),
        onAccentWhite = animateThemeColor(target.onAccentWhite, false, "theme_onAccentWhite"),
        sceneOverlayDark = animateThemeColor(target.sceneOverlayDark, false, "theme_sceneOverlayDark"),
    )
}

/**
 * Controller for the expanding radial circular-reveal theme wave radiating from the
 * exact tapped Light / Dark / System toggle button coordinates.
 */
@Stable
class ThemeRevealState(
    private val scope: CoroutineScope,
) {
    internal var origin by mutableStateOf(Offset.Unspecified)
    internal var waveTint by mutableStateOf(Color.Transparent)
    internal var ringAccent by mutableStateOf(Color.Transparent)
    internal var isAnimating by mutableStateOf(false)
    internal val progress = Animatable(0f)

    private var activeJob: Job? = null

    fun triggerWave(
        tapOrigin: Offset,
        targetIsDark: Boolean,
        reduceMotion: Boolean,
    ) {
        if (reduceMotion) return
        activeJob?.cancel()
        origin = tapOrigin
        waveTint = if (targetIsDark) DarkOpmColors.canvas else LightOpmColors.canvas
        ringAccent = if (targetIsDark) DarkOpmColors.zCitySky else LightOpmColors.heroGold
        isAnimating = true
        activeJob = scope.launch {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = OpmMotion.ThemeWaveMs,
                    easing = FastOutSlowInEasing,
                ),
            )
            isAnimating = false
        }
    }
}

@Composable
fun rememberThemeRevealState(): ThemeRevealState {
    val scope = rememberCoroutineScope()
    return remember(scope) { ThemeRevealState(scope) }
}

/**
 * Wraps the app root to draw a smooth 480ms radial circular-reveal theme wave radiating
 * outward from the exact tapped theme button position without blocking touch events.
 */
@Composable
fun ThemeRevealContainer(
    revealState: ThemeRevealState,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it },
    ) {
        content()

        if (revealState.isAnimating && containerSize.width > 0 && containerSize.height > 0) {
            val t = revealState.progress.value.coerceIn(0f, 1f)
            val widthF = containerSize.width.toFloat()
            val heightF = containerSize.height.toFloat()
            val center = if (revealState.origin != Offset.Unspecified) {
                revealState.origin
            } else {
                Offset(widthF * 0.5f, heightF * 0.5f)
            }
            val maxRadius = max(
                max(hypot(center.x, center.y), hypot(widthF - center.x, center.y)),
                max(hypot(center.x, heightF - center.y), hypot(widthF - center.x, heightF - center.y)),
            ).coerceAtLeast(1f)
            val currentRadius = (t * maxRadius * 1.06f).coerceAtLeast(1f)

            Canvas(modifier = Modifier.fillMaxSize()) {
                val veilAlpha = (1f - t) * 0.34f
                if (veilAlpha > 0.005f) {
                    val brush = Brush.radialGradient(
                        0.0f to revealState.waveTint.copy(alpha = veilAlpha * 0.25f),
                        0.68f to revealState.waveTint.copy(alpha = veilAlpha * 0.72f),
                        0.92f to revealState.ringAccent.copy(alpha = veilAlpha * 0.95f),
                        1.0f to Color.Transparent,
                        center = center,
                        radius = currentRadius,
                    )
                    drawCircle(
                        brush = brush,
                        radius = currentRadius,
                        center = center,
                    )
                }

                val ringAlpha = ((1f - t) * 0.85f).coerceIn(0f, 1f)
                if (ringAlpha > 0.01f) {
                    drawCircle(
                        color = revealState.ringAccent.copy(alpha = ringAlpha),
                        radius = currentRadius,
                        center = center,
                        style = Stroke(width = (10.dp.toPx() * (1f - t * 0.55f)).coerceAtLeast(2f)),
                    )
                }
            }
        }
    }
}

@Composable
fun OpmWorkoutTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    PlatformSystemBarsEffect(isDarkTheme = isDark)

    val targetColors = if (isDark) DarkOpmColors else LightOpmColors
    val opmColors = animateOpmColorTokens(target = targetColors, reduceMotion = reduceMotion)

    val roundedFontFamily = FontFamily(
        Font(Res.font.mplus_rounded_medium, FontWeight.Medium),
        Font(Res.font.mplus_rounded_bold, FontWeight.Bold),
        Font(Res.font.mplus_rounded_extrabold, FontWeight.ExtraBold),
    )
    val monoFontFamily = FontFamily(
        Font(Res.font.jetbrains_mono_bold, FontWeight.Bold),
    )
    val opmTypography = defaultOpmTypography(roundedFontFamily, monoFontFamily)

    val materialColorScheme = if (isDark) {
        darkColorScheme(
            primary = opmColors.heroGold,
            onPrimary = opmColors.heroGoldInk,
            secondary = opmColors.matchaMint,
            onSecondary = opmColors.onAccentWhite,
            tertiary = opmColors.zCitySky,
            background = opmColors.canvas,
            onBackground = opmColors.ink,
            surface = opmColors.surface,
            onSurface = opmColors.ink,
            surfaceVariant = opmColors.surfaceTint,
            onSurfaceVariant = opmColors.inkMuted,
            outline = opmColors.borderSoft,
            error = opmColors.streakRed,
            onError = opmColors.onAccentWhite,
        )
    } else {
        lightColorScheme(
            primary = opmColors.heroGold,
            onPrimary = opmColors.heroGoldInk,
            secondary = opmColors.matchaMint,
            onSecondary = opmColors.onAccentWhite,
            tertiary = opmColors.zCitySky,
            background = opmColors.canvas,
            onBackground = opmColors.ink,
            surface = opmColors.surface,
            onSurface = opmColors.ink,
            surfaceVariant = opmColors.surfaceTint,
            onSurfaceVariant = opmColors.inkMuted,
            outline = opmColors.borderSoft,
            error = opmColors.streakRed,
            onError = opmColors.onAccentWhite,
        )
    }

    val materialTypography = Typography(
        displaySmall = opmTypography.display,
        headlineMedium = opmTypography.headline,
        titleMedium = opmTypography.title,
        bodyMedium = opmTypography.body,
        labelMedium = opmTypography.label,
    )

    CompositionLocalProvider(
        LocalOpmColors provides opmColors,
        LocalOpmTypography provides opmTypography,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = materialTypography,
            content = content,
        )
    }
}
