package com.kemcho.keyboard

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONObject

/**
 * SharedPreferences-backed settings & custom dictionary store shared between
 * MainActivity and GujaratiImeService.
 */
class KeyboardPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var defaultMode: GujaratiRomanizer.Mode
        get() {
            val raw = prefs.getString(KEY_MODE, GujaratiRomanizer.Mode.CASUAL.name)
            return if (raw == GujaratiRomanizer.Mode.FORMAL.name) {
                GujaratiRomanizer.Mode.FORMAL
            } else {
                GujaratiRomanizer.Mode.CASUAL
            }
        }
        set(value) {
            prefs.edit().putString(KEY_MODE, value.name).apply()
        }

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION, true)
        set(value) {
            prefs.edit().putBoolean(KEY_VIBRATION, value).apply()
        }

    /**
     * Percentage scale factor from 80 to 130 (100 = default comfortable height).
     */
    var heightScalePercent: Int
        get() = prefs.getInt(KEY_HEIGHT_SCALE, DEFAULT_HEIGHT_PERCENT).coerceIn(80, 130)
        set(value) {
            prefs.edit().putInt(KEY_HEIGHT_SCALE, value.coerceIn(80, 130)).apply()
        }

    fun getCustomDictionary(): Map<String, String> {
        val raw = prefs.getString(KEY_CUSTOM_DICT, null) ?: return emptyMap()
        return try {
            val json = JSONObject(raw)
            val map = LinkedHashMap<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = json.getString(k)
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveCustomWord(gujaratiWord: String, romanWord: String) {
        val g = gujaratiWord.trim()
        val r = romanWord.trim()
        if (g.isEmpty() || r.isEmpty()) return

        val map = LinkedHashMap(getCustomDictionary())
        map[g] = r
        persistDictionary(map)
    }

    fun removeCustomWord(gujaratiWord: String) {
        val map = LinkedHashMap(getCustomDictionary())
        map.remove(gujaratiWord)
        persistDictionary(map)
    }

    var onlineMediaFeedUrl: String
        get() = prefs.getString(KEY_MEDIA_FEED_URL, "").orEmpty()
        set(value) {
            val trimmed = value.trim()
            prefs.edit().putString(KEY_MEDIA_FEED_URL, trimmed).apply()
        }

    private fun persistDictionary(map: Map<String, String>) {
        val json = JSONObject()
        for ((k, v) in map) {
            json.put(k, v)
        }
        prefs.edit().putString(KEY_CUSTOM_DICT, json.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "kemcho_keyboard_prefs"
        private const val KEY_MODE = "default_mode"
        private const val KEY_VIBRATION = "vibration_enabled"
        private const val KEY_HEIGHT_SCALE = "height_scale_percent"
        private const val KEY_CUSTOM_DICT = "custom_dictionary_json"
        private const val KEY_MEDIA_FEED_URL = "online_media_feed_url"
        const val DEFAULT_HEIGHT_PERCENT = 100
    }
}
