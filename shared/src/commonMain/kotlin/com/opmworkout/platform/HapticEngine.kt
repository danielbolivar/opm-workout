package com.opmworkout.platform

interface HapticEngine {
    fun lightTick()
    fun mediumTap()
    fun heavyLock()
    fun successCelebration()
    fun warningBuzz()
}

object NoOpHapticEngine : HapticEngine {
    override fun lightTick() = Unit
    override fun mediumTap() = Unit
    override fun heavyLock() = Unit
    override fun successCelebration() = Unit
    override fun warningBuzz() = Unit
}

expect fun createPlatformHapticEngine(): HapticEngine
