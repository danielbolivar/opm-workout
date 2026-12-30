package com.opmworkout

import androidx.compose.ui.window.ComposeUIViewController
import com.opmworkout.data.OpmAppStore
import com.opmworkout.ui.OpmWorkoutApp
import platform.UIKit.UIViewController

private val sharedStore: OpmAppStore by lazy { OpmAppStore.createDefault() }

@Suppress("unused")
fun MainViewController(): UIViewController = ComposeUIViewController {
    OpmWorkoutApp(store = sharedStore)
}
