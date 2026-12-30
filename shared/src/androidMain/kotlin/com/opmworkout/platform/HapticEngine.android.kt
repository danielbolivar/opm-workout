package com.opmworkout.platform

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

private class AndroidHapticEngine(
    private val context: Context,
) : HapticEngine {

    private fun vibrator(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private fun vibrate(effect: VibrationEffect) {
        try {
            val v = vibrator() ?: return
            if (!v.hasVibrator()) return
            v.vibrate(effect)
        } catch (_: Throwable) {
            // Gracefully ignore vibration failures on devices without haptic hardware
        }
    }

    override fun lightTick() {
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
        } else {
            VibrationEffect.createOneShot(12L, 70)
        }
        vibrate(effect)
    }

    override fun mediumTap() {
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
        } else {
            VibrationEffect.createOneShot(22L, 140)
        }
        vibrate(effect)
    }

    override fun heavyLock() {
        val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
        } else {
            VibrationEffect.createOneShot(45L, 230)
        }
        vibrate(effect)
    }

    override fun successCelebration() {
        val timings = longArrayOf(0L, 28L, 48L, 36L, 44L, 65L)
        val amplitudes = intArrayOf(0, 120, 0, 180, 0, 240)
        vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }

    override fun warningBuzz() {
        val timings = longArrayOf(0L, 35L, 45L, 35L)
        val amplitudes = intArrayOf(0, 180, 0, 180)
        vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }
}

actual fun createPlatformHapticEngine(): HapticEngine {
    val context = AndroidPlatformBridge.contextOrNull() ?: return NoOpHapticEngine
    return AndroidHapticEngine(context)
}
