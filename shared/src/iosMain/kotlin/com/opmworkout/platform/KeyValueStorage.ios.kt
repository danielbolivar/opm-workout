package com.opmworkout.platform

import platform.Foundation.NSUserDefaults

private class UserDefaultsKeyValueStorage(
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults,
) : KeyValueStorage {
    private val prefix = "opm_workout."

    override fun getString(key: String): String? = defaults.stringForKey(prefix + key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = prefix + key)
        defaults.synchronize()
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(prefix + key)
        defaults.synchronize()
    }

    override fun clear() {
        val dict = defaults.dictionaryRepresentation()
        dict.keys.forEach { rawKey ->
            val key = rawKey as? String ?: return@forEach
            if (key.startsWith(prefix)) {
                defaults.removeObjectForKey(key)
            }
        }
        defaults.synchronize()
    }
}

actual fun createPlatformKeyValueStorage(): KeyValueStorage = UserDefaultsKeyValueStorage()
