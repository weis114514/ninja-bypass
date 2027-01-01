package com.ninja.bypass

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 一条历史记录 */
data class HistoryEntry(
    val link: String,
    val author: String,
    val key: String?,
    val qqGroup: String,
    val timestamp: Long
) {
    val shortLink: String
        get() = link.removePrefix(LinkValidator.VALID_PREFIX).let {
            if (it.length > 24) it.take(24) + "…" else it
        }
}

/**
 * 历史记录存储（SharedPreferences + JSON，不引 Room）。
 * 只保留最近 [MAX_SIZE] 条，最新在前。
 */
class HistoryStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("ninja_history", Context.MODE_PRIVATE)

    fun load(): List<HistoryEntry> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val link = o.optString("link")
                if (link.isEmpty()) return@mapNotNull null
                HistoryEntry(
                    link = link,
                    author = o.optString("author", "-"),
                    key = if (o.isNull("key")) null else o.optString("key").ifEmpty { null },
                    qqGroup = o.optString("qq_group", "-"),
                    timestamp = o.optLong("ts", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(entry: HistoryEntry): List<HistoryEntry> {
        val merged = (listOf(entry) + load().filterNot { it.link == entry.link })
            .take(MAX_SIZE)
        save(merged)
        return merged
    }

    fun remove(link: String): List<HistoryEntry> {
        val left = load().filterNot { it.link == link }
        save(left)
        return left
    }

    fun clear(): List<HistoryEntry> {
        prefs.edit().remove(KEY).apply()
        return emptyList()
    }

    private fun save(list: List<HistoryEntry>) {
        val arr = JSONArray()
        list.forEach { e ->
            arr.put(JSONObject().apply {
                put("link", e.link)
                put("author", e.author)
                put("key", e.key ?: JSONObject.NULL)
                put("qq_group", e.qqGroup)
                put("ts", e.timestamp)
            })
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    companion object {
        private const val KEY = "entries"
        const val MAX_SIZE = 50
    }
}
