package com.opmworkout.platform

import androidx.compose.runtime.Composable

/**
 * Synchronizes platform edge-to-edge system bar icon appearance (light vs. dark icons)
 * whenever the effective theme brightness changes.
 */
@Composable
expect fun PlatformSystemBarsEffect(isDarkTheme: Boolean)
