package com.kemcho.keyboard

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.Executors

/**
 * Fetches online Stickers & GIFs from a configured public HTTPS JSON feed,
 * caches downloaded image/GIF bytes in cacheDir/media_cache/, and exposes
 * safe File references for Android InputConnectionCompat.commitContent().
 * Contains zero hardcoded API keys or secrets.
 */
class OnlineMediaRepository(context: Context) {

    data class OnlineMediaItem(
        val id: String,
        val title: String,
        val url: String,
        val mimeType: String,
        val isGif: Boolean
    )

    sealed class FetchResult {
        data class Success(val items: List<OnlineMediaItem>) : FetchResult()
        object NoFeedConfigured : FetchResult()
        object Offline : FetchResult()
        data class Error(val message: String) : FetchResult()
    }

    sealed class DownloadMediaResult {
        data class Success(val file: File, val mimeType: String) : DownloadMediaResult()
        data class Error(val message: String) : DownloadMediaResult()
    }

    private val appContext = context.applicationContext
    private val cacheDir = File(appContext.cacheDir, "media_cache").apply { mkdirs() }
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun fetchMedia(
        feedUrl: String,
        query: String,
        gifsOnly: Boolean,
        callback: (FetchResult) -> Unit
    ) {
        val baseUrl = feedUrl.trim()
        if (baseUrl.isEmpty()) {
            callback(FetchResult.NoFeedConfigured)
            return
        }
        if (!isValidHttpsUrl(baseUrl)) {
            callback(FetchResult.Error("Feed URL must start with https://"))
            return
        }
        if (!isNetworkAvailable()) {
            callback(FetchResult.Offline)
            return
        }

        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                val requestUrl = appendQueryParam(baseUrl, query)
                conn = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6000
                    readTimeout = 6000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    mainHandler.post {
                        callback(FetchResult.Error("Media feed returned HTTP $code"))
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
                        if (total > MAX_JSON_BYTES) {
                            mainHandler.post {
                                callback(FetchResult.Error("Media feed response too large"))
                            }
                            return@execute
                        }
                        out.write(buf, 0, read)
                        read = stream.read(buf)
                    }
                }

                val parsed = parseMediaJson(out.toString("UTF-8"), query, gifsOnly)
                mainHandler.post {
                    callback(FetchResult.Success(parsed))
                }
            } catch (_: Exception) {
                mainHandler.post {
                    callback(FetchResult.Error("Unable to load online media right now"))
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    fun downloadToCache(
        item: OnlineMediaItem,
        callback: (DownloadMediaResult) -> Unit
    ) {
        if (!isValidHttpsUrl(item.url)) {
            callback(DownloadMediaResult.Error("Invalid media URL"))
            return
        }

        val ext = extensionForMime(item.mimeType)
        val cachedFile = File(cacheDir, "${sha256Short(item.url)}.$ext")
        if (cachedFile.exists() && cachedFile.length() > 0L) {
            callback(DownloadMediaResult.Success(cachedFile, item.mimeType))
            return
        }

        if (!isNetworkAvailable()) {
            callback(DownloadMediaResult.Error("Offline"))
            return
        }

        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(item.url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    mainHandler.post {
                        callback(DownloadMediaResult.Error("HTTP $code"))
                    }
                    return@execute
                }

                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                conn.inputStream.use { stream ->
                    var read = stream.read(buf)
                    while (read != -1) {
                        total += read
                        if (total > MAX_MEDIA_BYTES) {
                            mainHandler.post {
                                callback(DownloadMediaResult.Error("Media too large"))
                            }
                            return@execute
                        }
                        out.write(buf, 0, read)
                        read = stream.read(buf)
                    }
                }

                cachedFile.writeBytes(out.toByteArray())
                mainHandler.post {
                    callback(DownloadMediaResult.Success(cachedFile, item.mimeType))
                }
            } catch (_: Exception) {
                mainHandler.post {
                    callback(DownloadMediaResult.Error("Download failed"))
                }
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun parseMediaJson(raw: String, query: String, gifsOnly: Boolean): List<OnlineMediaItem> {
        val trimmed = raw.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            val root = JSONObject(trimmed)
            root.optJSONArray("items") ?: root.optJSONArray("results") ?: JSONArray()
        }

        val normalizedQuery = query.trim().lowercase()
        val result = ArrayList<OnlineMediaItem>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val mediaUrl = obj.optString("url", "").trim()
            if (!isValidHttpsUrl(mediaUrl)) continue
            val title = obj.optString("title", "Sticker").trim().ifEmpty { "Sticker" }
            val typeRaw = obj.optString("type", "").trim().lowercase()
            val tagsRaw = obj.optString("tags", "").trim().lowercase()
            val isGif = typeRaw == "gif" || mediaUrl.lowercase().endsWith(".gif")
            if (gifsOnly && !isGif) continue
            if (!gifsOnly && isGif) continue

            if (normalizedQuery.isNotEmpty() && normalizedQuery != "trending") {
                val haystack = "${title.lowercase()} $tagsRaw"
                if (!haystack.contains(normalizedQuery)) {
                    // Keep items if feed already handles server-side filtering
                    if (array.length() > 10) continue
                }
            }

            val mime = when {
                isGif -> "image/gif"
                mediaUrl.lowercase().endsWith(".webp") -> "image/webp"
                else -> "image/png"
            }
            val id = obj.optString("id", sha256Short(mediaUrl))
            result.add(OnlineMediaItem(id, title, mediaUrl, mime, isGif))
            if (result.size >= 24) break
        }
        return result
    }

    private fun appendQueryParam(baseUrl: String, query: String): String {
        val clean = query.trim()
        if (clean.isEmpty()) return baseUrl
        val sep = if (baseUrl.contains("?")) "&" else "?"
        val encoded = URLEncoder.encode(clean, "UTF-8")
        return "$baseUrl${sep}q=$encoded"
    }

    private fun extensionForMime(mime: String): String {
        return when (mime) {
            "image/gif" -> "gif"
            "image/webp" -> "webp"
            else -> "png"
        }
    }

    private fun sha256Short(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder()
        for (i in 0 until 8) {
            sb.append(String.format("%02x", digest[i]))
        }
        return sb.toString()
    }

    private fun isNetworkAvailable(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val network = cm.activeNetwork ?: return false
                val caps = cm.getNetworkCapabilities(network) ?: return false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            } else {
                @Suppress("DEPRECATION")
                cm.activeNetworkInfo?.isConnected == true
            }
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val MAX_JSON_BYTES = 512 * 1024
        private const val MAX_MEDIA_BYTES = 4 * 1024 * 1024

        fun isValidHttpsUrl(raw: String): Boolean {
            return try {
                val url = URL(raw.trim())
                url.protocol.equals("https", ignoreCase = true) && url.host.isNotBlank()
            } catch (_: Exception) {
                false
            }
        }
    }
}
