package com.opmworkout.platform

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

private object IosUrlOpener : UrlOpener {
    override fun openUrl(url: String): Boolean {
        val nsUrl = NSURL.URLWithString(url) ?: return false
        val app = UIApplication.sharedApplication
        if (!app.canOpenURL(nsUrl)) return false
        app.openURL(nsUrl, options = emptyMap<Any?, Any>(), completionHandler = null)
        return true
    }
}

actual fun createPlatformUrlOpener(): UrlOpener = IosUrlOpener
