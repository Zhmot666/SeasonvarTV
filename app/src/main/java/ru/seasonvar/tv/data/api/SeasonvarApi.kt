package ru.seasonvar.tv.data.api

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.model.SeriesInfo
import java.util.concurrent.TimeUnit

class SeasonvarApi(
    private val client: OkHttpClient
) {
    fun fetchMainPage(): String {
        // Максимально «браузерный» запрос: CDN/сервер может отдавать свежий HTML (01.03)
        // только при таких заголовках. Без логина сайт может всё равно отдавать кэш — тогда
        // свежие даты видны только после входа.
        val request = Request.Builder()
            .url(BASE_URL)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8")
            .header("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.8")
            .header("Sec-Fetch-Dest", "document")
            .header("Sec-Fetch-Mode", "navigate")
            .header("Sec-Fetch-Site", "none")
            .header("Sec-Fetch-User", "?1")
            .header("Upgrade-Insecure-Requests", "1")
            .build()
        val response = client.newCall(request).execute()
        try {
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            return response.body?.string() ?: throw Exception("Empty response")
        } finally {
            response.close()
        }
    }

    fun fetchResumePage(): String {
        val request = Request.Builder()
            .url(RESUME_URL)
            .header("User-Agent", USER_AGENT)
            .header("Referer", BASE_URL)
            .build()
        val response = client.newCall(request).execute()
        try {
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            return response.body?.string() ?: throw Exception("Empty response")
        } finally {
            response.close()
        }
    }

    fun fetchSeriesPage(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()
        val response = client.newCall(request).execute()
        try {
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            return response.body?.string() ?: throw Exception("Empty response")
        } finally {
            response.close()
        }
    }

    /** Плейлист bepl.txt и любые абсолютные URL с тем же клиентом (куки). */
    fun fetchAbsoluteUrl(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Referer", BASE_URL)
            .build()
        val response = client.newCall(request).execute()
        try {
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            return response.body?.string() ?: throw Exception("Empty response")
        } finally {
            response.close()
        }
    }

    fun login(loginStr: String, password: String): Result<Unit> {
        if (loginStr.isBlank() || password.isBlank()) {
            return Result.failure(Exception("Введите логин и пароль"))
        }
        return try {
            // Предварительный запрос для получения начальных кук
            client.newCall(
                Request.Builder()
                    .url(BASE_URL)
                    .header("User-Agent", USER_AGENT)
                    .build()
            ).execute().close()
            
            val form = FormBody.Builder()
                .add("login", loginStr.trim())
                .add("password", password)
                .build()
            val response = client.newCall(
                Request.Builder()
                    .url("$BASE_URL?mod=login")
                    .post(form)
                    .header("User-Agent", USER_AGENT)
                    .header("Referer", BASE_URL)
                    .build()
            ).execute()
            try {
                val body = response.body?.string() ?: ""
                if (SeasonvarParser.isLoggedInFromHtml(body).not()) {
                    Result.failure(Exception("Неверный логин или пароль"))
                } else {
                    Result.success(Unit)
                }
            } finally {
                response.close()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        try {
            client.newCall(
                Request.Builder()
                    .url("$BASE_URL?mod=logout")
                    .header("User-Agent", USER_AGENT)
                    .build()
            ).execute().close()
        } catch (_: Exception) {}
    }

    companion object {
        private const val BASE_URL = "https://seasonvar.ru/"
        private const val RESUME_URL = "https://seasonvar.ru/resume"
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"

        fun create(cookieStore: ru.seasonvar.tv.data.prefs.CookieStore): SeasonvarApi {
            val client = OkHttpClient.Builder()
                .cookieJar(cookieStore)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
            return SeasonvarApi(client)
        }
    }
}
