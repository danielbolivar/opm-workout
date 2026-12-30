package com.opmworkout.platform

import android.content.Context

/**
 * Holds application context and optional Activity-scoped permission launcher registered by MainActivity.
 */
object AndroidPlatformBridge {
    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var notificationPermissionRequester: (((Boolean) -> Unit) -> Unit)? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun requireContext(): Context =
        checkNotNull(appContext) {
            "AndroidPlatformBridge.init(context) must be called in MainActivity.onCreate before creating OpmAppStore."
        }

    fun contextOrNull(): Context? = appContext

    fun registerNotificationPermissionRequester(requester: ((Boolean) -> Unit) -> Unit) {
        notificationPermissionRequester = requester
    }

    fun clearNotificationPermissionRequester() {
        notificationPermissionRequester = null
    }

    internal fun requestNotificationPermission(onResult: (Boolean) -> Unit) {
        val requester = notificationPermissionRequester
        if (requester != null) {
            requester(onResult)
        } else {
            onResult(false)
        }
    }
}
