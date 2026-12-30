package com.opmworkout.platform

import android.content.Context
import android.content.Intent
import android.net.Uri

private class AndroidUrlOpener(
    private val context: Context,
) : UrlOpener {
    override fun openUrl(url: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

actual fun createPlatformUrlOpener(): UrlOpener {
    val context = AndroidPlatformBridge.contextOrNull() ?: return NoOpUrlOpener
    return AndroidUrlOpener(context)
}
