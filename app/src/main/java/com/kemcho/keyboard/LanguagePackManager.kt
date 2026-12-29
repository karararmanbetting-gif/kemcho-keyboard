package com.kemcho.keyboard

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Manages enabled language modules (Gujarati, Hindi, English) and optional
 * downloadable HTTPS JSON dictionary packs cached in internal storage.
 */
class LanguagePackManager(context: Context) {

    enum class LanguageCode(val code: String, val badge: String, val displayName: String) {
        GUJARATI("gu", "ગુ", "Gujarati"),
        HINDI("hi", "हि", "Hindi"),
        ENGLISH("en", "EN", "English")
    }

    sealed class DownloadResult {
        data class Success(val wordCount: Int) : DownloadResult()
        data class Error(val message: String) : DownloadResult()
    }

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val packDir = File(appContext.filesDir, "lang_packs").apply { mkdirs() }
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun getEnabledLanguages(): List<LanguageCode> {
        val raw = prefs.getString(KEY_ENABLED_LANGS, DEFAULT_ENABLED).orEmpty()
        val parsed = raw.split(",")
            .mapNotNull { token -> LanguageCode.values().firstOrNull { it.code == token.trim() } }
            .distinct()
        val result = ArrayList<LanguageCode>()
        // Gujarati is always kept enabled as the primary language
        result.add(LanguageCode.GUJARATI)
        for (lang in parsed) {
            if (!result.contains(lang)) {
                result.add(lang)
            }
        }
        return result
    }

    fun isLanguageEnabled(lang: LanguageCode): Boolean {
        if (lang == LanguageCode.GUJARATI) return true
        return getEnabledLanguages().contains(lang)
    }

    fun setLanguageEnabled(lang: LanguageCode, enabled: Boolean) {
        if (lang == LanguageCode.GUJARATI) return
        val current = ArrayList(getEnabledLanguages())
        if (enabled && !current.contains(lang)) {
            current.add(lang)
        } else if (!enabled) {
            current.remove(lang)
        }
        val csv = current.joinToString(",") { it.code }
        prefs.edit().putString(KEY_ENABLED_LANGS, csv).apply()
    }

    fun getPackWordCount(lang: LanguageCode): Int {
        return loadPackWords(lang).size
    }

    fun loadPackWords(lang: LanguageCode): Map<String, String> {
        val file = File(packDir, "${lang.code}.json")
        if (!file.exists()) return emptyMap()
        return try {
            val raw = file.readText(Charsets.UTF_8)
            parsePackJson(raw)
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun downloadPackFromUrl(
        lang: LanguageCode,
        rawUrl: String,
        callback: (DownloadResult) -> Unit
    ) {
        val urlText = rawUrl.trim()
        if (!OnlineMediaRepository.isValidHttpsUrl(urlText)) {
            callback(DownloadResult.Error("Enter a valid https:// JSON pack URL."))
            return
        }

        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                val url = URL(urlText)
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    mainHandler.post {
                        callback(DownloadResult.Error("Server returned HTTP $code."))
                    }
                    return@execute
                }

                val out = ByteArrayOutputStream()
                val buf = ByteArray(4096)
                var total = 0
                conn.inputStream.use { stream ->
                    var read = stream.read(buf)
                    while (read != -1) {
                        total += read
                        if (total > MAX_PACK_BYTES) {
                            mainHandler.post {
                                callback(DownloadResult.Error("Language pack exceeds 512 KB limit."))
                            }
                            return@execute
                        }
                        out.write(buf, 0, read)
                        read = stream.read(buf)
                    }
                }

                val jsonText = out.toString("UTF-8")
                val words = parsePackJson(jsonText)
                if (words.isEmpty()) {
                    mainHandler.post {
                        callback(DownloadResult.Error("No valid word mappings found in JSON."))
                    }
                    return@execute
                }

                val targetFile = File(packDir, "${lang.code}.json")
                targetFile.writeText(jsonText, Charsets.UTF_8)
                setLanguageEnabled(lang, true)
                mainHandler.post {
                    callback(DownloadResult.Success(words.size))
                }
            } catch (_: Exception) {
                mainHandler.post {
                    callback(DownloadResult.Error("Could not download pack. Check connection and URL."))
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun parsePackJson(raw: String): Map<String, String> {
        val root = JSONObject(raw)
        val obj = if (root.has("words")) root.optJSONObject("words") ?: return emptyMap() else root
        val map = LinkedHashMap<String, String>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next().trim()
            val v = obj.optString(k, "").trim()
            if (k.isNotEmpty() && v.isNotEmpty()) {
                map[k] = v
            }
        }
        return map
    }

    companion object {
        private const val PREFS_NAME = "kemcho_keyboard_prefs"
        private const val KEY_ENABLED_LANGS = "enabled_languages_csv"
        private const val DEFAULT_ENABLED = "gu,hi,en"
        private const val MAX_PACK_BYTES = 512 * 1024
    }
}
