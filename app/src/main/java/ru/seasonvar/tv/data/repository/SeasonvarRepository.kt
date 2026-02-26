package ru.seasonvar.tv.data.repository

import org.jsoup.Jsoup
import ru.seasonvar.tv.data.api.SeasonvarApi
import ru.seasonvar.tv.data.api.SeasonvarParser
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.model.SeriesInfo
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

    fun login(loginStr: String, password: String): Result<Unit> {
        return api.login(loginStr, password)
    }

    fun logout() {
        cookieStore.clear()
        api.logout()
    }

    companion object {
        fun create(appDir: File): SeasonvarRepository {
            val cookieStore = ru.seasonvar.tv.data.prefs.CookieStore(File(appDir, "cookies"))
            val api = SeasonvarApi.create(cookieStore)
            return SeasonvarRepository(api, cookieStore)
        }
    }
}
