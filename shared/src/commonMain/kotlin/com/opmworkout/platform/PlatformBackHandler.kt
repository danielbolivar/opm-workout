package com.opmworkout.platform

import androidx.compose.runtime.Composable

/**
 * Cross-platform system back gesture / button handler.
 * Uses AndroidX [androidx.activity.compose.BackHandler] on Android and no-op on iOS
 * (where native edge-swipe gestures are handled by UIKit).
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)
