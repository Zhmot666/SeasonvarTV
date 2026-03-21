package ru.seasonvar.tv.data.prefs

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import ru.seasonvar.tv.data.model.SeriesItem

/**
 * Локальное избранное (id + поля для открытия карточки).
 */
class FavoritesStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getAll(): List<SeriesItem> {
        val raw = prefs.getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SeriesItem(
                            id = o.optString("id"),
                            url = o.optString("url"),
                            title = o.optString("title"),
                            season = o.optInt("season", 0),
                            episodeStr = o.optString("episodeStr"),
                            playerUrl = o.optString("playerUrl"),
                            posterUrl = o.optString("posterUrl")
                        )
                    )
                }
            }.filter { it.id.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun isFavorite(id: String): Boolean = getAll().any { it.id == id }

    fun add(item: SeriesItem) {
        val list = getAll().filter { it.id != item.id }.toMutableList()
        list.add(0, item)
        save(list)
    }

    fun remove(id: String) {
        save(getAll().filter { it.id != id })
    }

    fun toggle(item: SeriesItem): Boolean {
        return if (isFavorite(item.id)) {
            remove(item.id)
            false
        } else {
            add(item)
            true
        }
    }

    private fun save(items: List<SeriesItem>) {
        val arr = JSONArray()
        for (s in items) {
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("url", s.url)
                    put("title", s.title)
                    put("season", s.season)
                    put("episodeStr", s.episodeStr)
                    put("playerUrl", s.playerUrl)
                    put("posterUrl", s.posterUrl)
                }
            )
        }
        prefs.edit().putString(KEY_ITEMS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS = "seasonvar_favorites"
        private const val KEY_ITEMS = "items_json"
    }
}
