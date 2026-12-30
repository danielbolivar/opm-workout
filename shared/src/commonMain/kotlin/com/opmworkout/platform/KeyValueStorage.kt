package com.opmworkout.platform

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
    fun clear()
}

class InMemoryKeyValueStorage : KeyValueStorage {
    private val map = LinkedHashMap<String, String>()

    override fun getString(key: String): String? = map[key]

    override fun putString(key: String, value: String) {
        map[key] = value
    }

    override fun remove(key: String) {
        map.remove(key)
    }

    override fun clear() {
        map.clear()
    }
}

expect fun createPlatformKeyValueStorage(): KeyValueStorage
