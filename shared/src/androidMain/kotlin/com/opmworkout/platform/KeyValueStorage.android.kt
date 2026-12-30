package com.opmworkout.platform

import android.content.Context
import android.content.SharedPreferences

private class SharedPrefsKeyValueStorage(
    private val prefs: SharedPreferences,
) : KeyValueStorage {
    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}

actual fun createPlatformKeyValueStorage(): KeyValueStorage {
    val context = AndroidPlatformBridge.contextOrNull()
        ?: return InMemoryKeyValueStorage()
    val prefs = context.getSharedPreferences("opm_workout_store", Context.MODE_PRIVATE)
    return SharedPrefsKeyValueStorage(prefs)
}
