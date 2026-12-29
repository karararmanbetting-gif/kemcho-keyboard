package com.kemcho.keyboard

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Loads bundled offline mega-dictionaries, English autocomplete words, and
 * contextual next-word predictions from app/src/main/assets/.
 *
 * Uses streaming TSV loading so startup stays fast and avoids JVM <clinit> size limits.
 */
class OfflineAssetStore(private val context: Context) {

    @Volatile
    var gujaratiWords: Map<String, String> = emptyMap()
        private set

    @Volatile
    var hindiWords: Map<String, String> = emptyMap()
        private set

    @Volatile
    var englishWords: List<String> = emptyList()
        private set

    @Volatile
    private var nextWordMap: Map<String, List<String>> = emptyMap()

    @Volatile
    var isLoaded: Boolean = false
        private set

    fun loadAll() {
        val gu = loadKeyValueTsv("gu_mega_dict.tsv")
        val hi = loadKeyValueTsv("hi_mega_dict.tsv")
        val en = loadWordList("english_words_common.tsv")
        val next = loadNextWordPredictions("next_word_predictions.tsv")

        gujaratiWords = gu
        hindiWords = hi
        englishWords = en
        nextWordMap = next
        isLoaded = true
    }

    /**
     * Returns up to [limit] English word/acronym suggestions starting with [prefix].
     * Uppercase acronyms (like "VC", "OTP", "PDF") are prioritized when exact prefix matches.
     */
    fun getEnglishSuggestions(prefix: String, limit: Int = 3): List<String> {
        val clean = prefix.trim()
        if (clean.isEmpty()) return emptyList()
        val lower = clean.lowercase()
        val exactAcronym = ArrayList<String>()
        val others = ArrayList<String>()

        for (word in englishWords) {
            val wl = word.lowercase()
            if (wl.startsWith(lower)) {
                if (word.length >= 2 && word.all { it.isUpperCase() }) {
                    exactAcronym.add(word)
                } else {
                    others.add(word)
                }
            }
            if (exactAcronym.size + others.size >= 40) break
        }

        val combined = ArrayList<String>(limit)
        val seen = HashSet<String>()
        // Prioritize exact match first (e.g. typing "VC" always keeps "VC" in slot 1)
        for (list in listOf(exactAcronym, others)) {
            for (item in list) {
                if (item.equals(clean, ignoreCase = true) && seen.add(item.lowercase())) {
                    combined.add(item)
                }
            }
        }
        // Then shortest acronyms, then shortest normal words
        exactAcronym.sortBy { it.length }
        for (item in exactAcronym) {
            if (combined.size >= limit) break
            if (seen.add(item.lowercase())) combined.add(item)
        }
        others.sortBy { it.length }
        for (item in others) {
            if (combined.size >= limit) break
            if (seen.add(item.lowercase())) combined.add(item)
        }
        return combined.take(limit)
    }

    /**
     * Returns up to 3 natural next-word predictions after [lastWord] in language [langCode] ("gu", "hi", "en").
     */
    fun getNextWordPredictions(langCode: String, lastWord: String): List<String> {
        val key = "${langCode.lowercase()}|${lastWord.trim().lowercase()}"
        return nextWordMap[key]?.take(3) ?: emptyList()
    }

    private fun loadKeyValueTsv(assetName: String): Map<String, String> {
        val map = LinkedHashMap<String, String>()
        try {
            context.assets.open(assetName).use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val trimmed = line.trim()
                        if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                            val tabIdx = trimmed.indexOf('\t')
                            if (tabIdx > 0 && tabIdx < trimmed.length - 1) {
                                val k = trimmed.substring(0, tabIdx).trim()
                                val v = trimmed.substring(tabIdx + 1).trim()
                                if (k.isNotEmpty() && v.isNotEmpty()) {
                                    map[k] = v
                                }
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        } catch (_: Exception) {
            // Safe fallback if asset missing
        }
        return map
    }

    private fun loadWordList(assetName: String): List<String> {
        val list = ArrayList<String>()
        try {
            context.assets.open(assetName).use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val trimmed = line.trim()
                        if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                            list.add(trimmed)
                        }
                        line = reader.readLine()
                    }
                }
            }
        } catch (_: Exception) {
            // Safe fallback if asset missing
        }
        return list
    }

    private fun loadNextWordPredictions(assetName: String): Map<String, List<String>> {
        val map = HashMap<String, List<String>>()
        try {
            context.assets.open(assetName).use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        val parts = line.trim().split('\t')
                        if (parts.size == 3) {
                            val lang = parts[0].trim().lowercase()
                            val prev = parts[1].trim().lowercase()
                            val preds = parts[2].split(',').map { it.trim() }.filter { it.isNotEmpty() }
                            if (lang.isNotEmpty() && prev.isNotEmpty() && preds.isNotEmpty()) {
                                map["$lang|$prev"] = preds
                            }
                        }
                        line = reader.readLine()
                    }
                }
            }
        } catch (_: Exception) {
            // Safe fallback if asset missing
        }
        return map
    }
}
