package com.opmworkout.android

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.opmworkout.data.OpmAppStore
import com.opmworkout.platform.AndroidPlatformBridge
import com.opmworkout.ui.OpmWorkoutApp

class MainActivity : ComponentActivity() {
    private var pendingNotificationCallback: ((Boolean) -> Unit)? = null

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val callback = pendingNotificationCallback
            pendingNotificationCallback = null
            callback?.invoke(granted)
        }

    private lateinit var store: OpmAppStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AndroidPlatformBridge.init(applicationContext)
        AndroidPlatformBridge.registerNotificationPermissionRequester { onResult ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pendingNotificationCallback = onResult
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                onResult(true)
            }
        }

        store = AppStoreHolder.getOrCreate()

        setContent {
            OpmWorkoutApp(store = store)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::store.isInitialized) {
            store.refreshDay()
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            AndroidPlatformBridge.clearNotificationPermissionRequester()
        }
        super.onDestroy()
    }
}

private object AppStoreHolder {
    @Volatile
    private var instance: OpmAppStore? = null

    fun getOrCreate(): OpmAppStore =
        instance ?: synchronized(this) {
            instance ?: OpmAppStore.createDefault().also { instance = it }
        }
}
