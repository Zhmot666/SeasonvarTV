package ru.seasonvar.tv.data.api

import android.util.Log
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.model.SeriesInfo
import ru.seasonvar.tv.data.model.SeriesItem

object SeasonvarParser {

    private const val TAG = "SeasonvarParser"
    private const val BASE_URL = "https://seasonvar.ru/"
    const val PLAYER_URL_TEMPLATE = "https://angrycdn.net/player/%s/"
    const val POSTER_URL_TEMPLATE = "https://cdn.bigsv.ru/oblojka/%s.jpg"
    const val POSTER_SMALL_URL_TEMPLATE = "https://cdn.bigsv.ru/oblojka/small/%s.jpg"

    private val seasonPattern = Regex("""\((\d+)\s*сезон\)""", RegexOption.IGNORE_CASE)
    private val serialIdPattern = Regex("""serial-(\d+)-""", RegexOption.IGNORE_CASE)

    fun isLoggedInFromHtml(html: String): Boolean {
        val doc = Jsoup.parse(html)
        return isLoggedInFromDoc(doc)
    }

    fun isLoggedInFromDoc(doc: Document): Boolean {
        val logoutLink = doc.select("a[href*=mod=logout]").first()
        val userProfile = doc.select("a[href*=mod=synch]").first()
        val isLogged = logoutLink != null || userProfile != null
        Log.d(TAG, "isLoggedInFromDoc: logoutLink=${logoutLink!=null}, userProfile=${userProfile!=null} -> result=$isLogged")
        return isLogged
    }

    fun parseSeriesList(html: String): List<NewsBlock> {
        val doc = Jsoup.parse(html)
        val blocks = mutableListOf<NewsBlock>()
        for (newsDiv in doc.select("div.news")) {
            val head = newsDiv.select("div.news-head").first()
            val dateStr = head?.text()?.trim() ?: ""
            val items = mutableListOf<SeriesItem>()
            for (a in newsDiv.select("a[href][data-id]")) {
                val sid = a.attr("data-id") ?: continue
                val href = a.attr("href")
                val url = resolveUrl(BASE_URL, href)
                val newsW = a.select("div.news-w").first()
                val newsN = a.select("div.news_n").first()
                val newsS = a.select("span.news_s").first()
                val season = parseSeasonFromNewsW(newsW?.text() ?: "")
                val title = newsN?.text()?.trim() ?: ""
                val episodeStr = newsS?.text()?.trim() ?: ""
                val playerUrl = PLAYER_URL_TEMPLATE.format(sid)
                val posterUrl = POSTER_URL_TEMPLATE.format(sid)
                items.add(
                    SeriesItem(
                        id = sid,
                        url = url,
                        title = title,
                        season = season,
                        episodeStr = episodeStr,
                        playerUrl = playerUrl,
                        posterUrl = posterUrl
                    )
                )
            }
            if (dateStr.isNotEmpty() || items.isNotEmpty()) {
                blocks.add(NewsBlock(date = dateStr, items = items))
            }
        }
        return blocks
    }

    private fun parseSeasonFromNewsW(text: String): Int {
        val match = seasonPattern.find(text) ?: return 1
        return match.groupValues[1].toIntOrNull() ?: 1
    }

    fun parseResumeBlocks(html: String): List<NewsBlock> {
        val doc = Jsoup.parse(html)
        
        if (!isLoggedInFromDoc(doc)) {
            Log.w(TAG, "parseResumeBlocks: Not logged in according to HTML content, returning empty list.")
            return emptyList()
        }

        val blocks = mutableListOf<NewsBlock>()
        
        val mainItems = parseResumeList(doc)
        if (mainItems.isNotEmpty()) {
            blocks.add(resumeItemsToBlock(mainItems, "На чём остановились"))
        }
        
        val tabs = listOf(
            "marks-nonew" to "Нет новых серий",
            "marks-want" to "Хочу посмотреть",
            "marks-watched" to "Посмотрел"
        )
        
        for ((tabId, title) in tabs) {
            val items = parseResumeListFromTab(doc, tabId)
            if (items.isNotEmpty()) {
                blocks.add(resumeItemsToBlock(items, title))
            }
        }
        
        return blocks
    }

    private fun parseResumeList(doc: Document): List<ResumeItem> {
        val container = doc.select("div.pgs-marks-bn").first()
        if (container == null) {
            return emptyList()
        }
        val items = mutableListOf<ResumeItem>()
        for (a in container.select("a[href*=serial-]")) {
            val href = a.attr("href")
            val m = serialIdPattern.find(href) ?: continue
            val sid = m.groupValues[1]
            val url = resolveUrl(BASE_URL, href)
            val title = a.text().replace("&nbsp;", " ").trim()
            val playerUrl = PLAYER_URL_TEMPLATE.format(sid)
            items.add(ResumeItem(id = sid, title = title, url = url, playerUrl = playerUrl))
        }
        return items
    }

    private fun parseResumeListFromTab(doc: Document, tab: String): List<ResumeItem> {
        val li = doc.select("li[data-tabr=$tab]").first() ?: return emptyList()
        val items = mutableListOf<ResumeItem>()
        for (el in li.select("div.pgs-marks-el")) {
            val a = el.select("a[href*=serial-]").first() ?: continue
            val href = a.attr("href")
            val m = serialIdPattern.find(href) ?: continue
            val sid = m.groupValues[1]
            val urlPart = href.split("#")[0]
            val url = resolveUrl(BASE_URL, urlPart)
            val nameEl = el.select(".pgs-marks-name").first()
            val title = (nameEl?.text() ?: a.text()).replace("&nbsp;", " ").trim()
            val playerUrl = PLAYER_URL_TEMPLATE.format(sid)
            items.add(ResumeItem(id = sid, title = title, url = url, playerUrl = playerUrl))
        }
        return items
    }

    fun resumeItemsToBlock(items: List<ResumeItem>, blockTitle: String): NewsBlock {
        val seriesItems = items.map {
            SeriesItem(
                id = it.id,
                url = it.url,
                title = it.title,
                season = 1,
                episodeStr = "",
                playerUrl = it.playerUrl,
                posterUrl = POSTER_URL_TEMPLATE.format(it.id)
            )
        }
        return NewsBlock(date = blockTitle, items = seriesItems)
    }

    fun parseSeriesInfo(html: String): SeriesInfo {
        val doc = Jsoup.parse(html)
        val description = parseSeriesDescription(doc)
        var genre = ""
        doc.select("span[itemprop=genre]").first()?.let { genre = it.text().trim() }
        var country = ""
        var year = ""
        var imdb = ""
        var kinopoisk = ""
        for (div in doc.select("div.pgs-sinfo_list")) {
            val text = div.text()
            Regex("Страна:\\s*(.+)").find(text)?.let { country = it.groupValues[1].trim() }
            Regex("Вышел:\\s*(\\d+)").find(text)?.let { year = it.groupValues[1] }
            Regex("IMDB:\\s*([\\d.]+)").find(text)?.let { imdb = it.groupValues[1] }
            Regex("КиноПоиск:\\s*([\\d.]+)").find(text)?.let { kinopoisk = it.groupValues[1] }
        }
        return SeriesInfo(
            description = description,
            genre = genre,
            country = country,
            year = year,
            imdb = imdb,
            kinopoisk = kinopoisk
        )
    }

    private fun parseSeriesDescription(doc: Document): String {
        doc.select("meta[name=description]").first()?.attr("content")?.let { return it.trim() }
        doc.select("p[itemprop=description]").first()?.text()?.let { return it.trim() }
        return ""
    }

    private fun resolveUrl(base: String, href: String): String {
        return when {
            href.startsWith("http://") || href.startsWith("https://") -> href
            href.startsWith("/") -> base.trimEnd('/') + href
            else -> base.trimEnd('/') + "/" + href
        }
    }

    data class ResumeItem(val id: String, val title: String, val url: String, val playerUrl: String)
}
