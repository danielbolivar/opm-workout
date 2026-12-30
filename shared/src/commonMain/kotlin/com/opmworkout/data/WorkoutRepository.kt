package com.opmworkout.data

import com.opmworkout.platform.KeyValueStorage
import kotlinx.serialization.json.Json

class WorkoutRepository(
    private val storage: KeyValueStorage,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    fun load(): PersistedAppState {
        val raw = storage.getString(STATE_KEY) ?: return PersistedAppState()
        return runCatching {
            json.decodeFromString(PersistedAppState.serializer(), raw)
        }.getOrElse {
            PersistedAppState()
        }
    }

    fun save(state: PersistedAppState) {
        val encoded = json.encodeToString(PersistedAppState.serializer(), state)
        storage.putString(STATE_KEY, encoded)
    }

    fun clear() {
        storage.remove(STATE_KEY)
    }

    companion object {
        private const val STATE_KEY = "opm_app_state_v1"
    }
}
