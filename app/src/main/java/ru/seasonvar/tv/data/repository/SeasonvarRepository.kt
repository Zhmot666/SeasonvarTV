package ru.seasonvar.tv.data.repository

import android.os.Build
import android.webkit.CookieManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.jsoup.Jsoup
import ru.seasonvar.tv.data.api.SeasonvarApi
import ru.seasonvar.tv.data.api.SeasonvarParser
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.model.SeriesDetailContent
import ru.seasonvar.tv.data.model.SeriesEpisode
import ru.seasonvar.tv.data.model.SeriesInfo
import ru.seasonvar.tv.data.model.SeriesPlayerMeta
import java.io.File

class SeasonvarRepository(
    private val api: SeasonvarApi,
    private val cookieStore: ru.seasonvar.tv.data.prefs.CookieStore
) {

    fun loadMainCatalog(): Result<Pair<Boolean, List<NewsBlock>>> {
        return runCatching {
            val html = api.fetchMainPage()
            val doc = Jsoup.parse(html)
            val isLoggedIn = SeasonvarParser.isLoggedInFromDoc(doc)
            val blocks = SeasonvarParser.parseSeriesList(html)
            isLoggedIn to blocks
        }
    }

    fun loadResumeBlocks(): Result<List<NewsBlock>> {
        return runCatching {
            val html = api.fetchResumePage()
            SeasonvarParser.parseResumeBlocks(html)
        }
    }

    /** Каталог: только «Хочу посмотреть», «Посмотрел», «Есть обновления». */
    fun loadResumeCatalogBlocks(): Result<List<NewsBlock>> {
        return runCatching {
            val html = api.fetchResumePage()
            SeasonvarParser.parseResumeCatalogBlocks(html)
        }
    }

    fun isLoggedIn(): Boolean {
        // Этот метод лучше не использовать, т.к. он делает лишний запрос.
        // Вместо него проверяем статус в ответе от другого запроса.
        return try {
            val html = api.fetchMainPage()
            SeasonvarParser.isLoggedInFromHtml(html)
        } catch (e: Exception) {
            false
        }
    }

    fun loadSeriesInfo(seriesUrl: String): Result<SeriesInfo> {
        return runCatching {
            val html = api.fetchSeriesPage(seriesUrl)
            SeasonvarParser.parseSeriesInfo(html)
        }
    }

    /**
     * Страница сериала + список серий из bepl.txt (озвучка по умолчанию).
     */
    fun loadSeriesDetailContent(seriesUrl: String): Result<SeriesDetailContent> {
        return runCatching {
            val html = api.fetchSeriesPage(seriesUrl)
            val info = SeasonvarParser.parseSeriesInfo(html)
            val meta = SeasonvarParser.parseSeriesPlayerMeta(html)
            if (meta == null) {
                return@runCatching SeriesDetailContent(info, null, emptyList(), null)
            }
            val path = meta.playlistByTranslationId[meta.defaultTranslationId]
                ?: meta.playlistByTranslationId.values.firstOrNull()
                ?: return@runCatching SeriesDetailContent(info, meta, emptyList(), meta.defaultTranslationId)
            val fullUrl = SeasonvarParser.resolveSeasonvarUrl(path)
            val body = api.fetchAbsoluteUrl(fullUrl)
            val episodes = SeasonvarParser.parseBeplPlaylist(body)
            SeriesDetailContent(info, meta, episodes, meta.defaultTranslationId)
        }
    }

    /** Список серий для другой озвучки (без повторной загрузки HTML). */
    fun loadEpisodesForPlaylistPath(relativePath: String): Result<List<SeriesEpisode>> {
        return runCatching {
            val fullUrl = SeasonvarParser.resolveSeasonvarUrl(relativePath)
            val body = api.fetchAbsoluteUrl(fullUrl)
            SeasonvarParser.parseBeplPlaylist(body)
        }
    }

    fun login(loginStr: String, password: String): Result<Unit> {
        return api.login(loginStr, password)
    }

    fun logout() {
        cookieStore.clear()
        api.logout()
    }

    /**
     * Переносит куки OkHttp (seasonvar) в [CookieManager], чтобы WebView мог отправлять сессию
     * при загрузке внешнего плеера (вместе с Referer).
     */
    fun syncCookiesForWebView(cookieManager: CookieManager) {
        cookieManager.setAcceptCookie(true)
        val bases = listOf("https://seasonvar.ru/", "https://www.seasonvar.ru/")
        for (base in bases) {
            val httpUrl = base.toHttpUrlOrNull() ?: continue
            for (c in cookieStore.loadForRequest(httpUrl)) {
                cookieManager.setCookie(base, "${c.name}=${c.value}")
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            cookieManager.flush()
        }
    }

    companion object {
        fun create(appDir: File): SeasonvarRepository {
            val cookieStore = ru.seasonvar.tv.data.prefs.CookieStore(File(appDir, "cookies"))
            val api = SeasonvarApi.create(cookieStore)
            return SeasonvarRepository(api, cookieStore)
        }
    }
}
