package com.chronospire.wear.engine

import android.content.Context
import com.chronospire.wear.model.MetaProgress
import com.chronospire.wear.model.RunSaveData
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SaveRepository(context: Context) {
    private val prefs = context.getSharedPreferences("chrono_spire_wear_v2", Context.MODE_PRIVATE)
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun loadMeta(): MetaProgress {
        val raw = prefs.getString(KEY_META, null) ?: return MetaProgress()
        return runCatching { json.decodeFromString<MetaProgress>(raw) }.getOrDefault(MetaProgress())
    }

    fun saveMeta(meta: MetaProgress) {
        prefs.edit().putString(KEY_META, json.encodeToString(meta)).apply()
    }

    fun loadRun(): RunSaveData? {
        val raw = prefs.getString(KEY_RUN, null) ?: return null
        return runCatching { json.decodeFromString<RunSaveData>(raw) }.getOrNull()
    }

    fun saveRun(run: RunSaveData?) {
        if (run == null) prefs.edit().remove(KEY_RUN).apply()
        else prefs.edit().putString(KEY_RUN, json.encodeToString(run)).apply()
    }

    companion object {
        private const val KEY_META = "meta_v26"
        private const val KEY_RUN = "run_v26"
    }
}
