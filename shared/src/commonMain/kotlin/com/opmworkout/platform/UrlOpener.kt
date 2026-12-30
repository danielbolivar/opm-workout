package com.opmworkout.platform

interface UrlOpener {
    fun openUrl(url: String): Boolean
}

object NoOpUrlOpener : UrlOpener {
    override fun openUrl(url: String): Boolean = false
}

expect fun createPlatformUrlOpener(): UrlOpener
