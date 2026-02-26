package ru.seasonvar.tv.data.prefs

import android.util.Log
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

class CookieStore(private val storageDir: File) : CookieJar {

    private val TAG = "CookieStore"
    private val cookies = CopyOnWriteArrayList<Cookie>()
    private val file get() = File(storageDir, "cookies.txt")

    init {
        storageDir.mkdirs()
        loadFromDisk()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val now = System.currentTimeMillis()
        
        // Удаляем просроченные
        cookies.removeAll { it.expiresAt < now }
        
        // Выбираем подходящие для данного URL
        val matchedCookies = cookies.filter { it.matches(url) }
        
        if (matchedCookies.isNotEmpty()) {
            Log.d(TAG, "loadForRequest: sending ${matchedCookies.size} cookies for ${url.host}")
            matchedCookies.forEach { 
                Log.v(TAG, "  Cookie: ${it.name}=${it.value}") 
            }
        }
        
        return matchedCookies
    }

    override fun saveFromResponse(url: HttpUrl, responseCookies: List<Cookie>) {
        if (responseCookies.isEmpty()) return
        
        Log.d(TAG, "saveFromResponse: received ${responseCookies.size} cookies from ${url.host}")
        
        for (newCookie in responseCookies) {
            // Удаляем старую куку с тем же именем и доменом
            cookies.removeAll { it.name == newCookie.name && it.domain == newCookie.domain && it.path == newCookie.path }
            cookies.add(newCookie)
            Log.v(TAG, "  Saved: ${newCookie.name}=${newCookie.value} (domain=${newCookie.domain})")
        }
        
        saveToDisk()
    }

    fun clear() {
        cookies.clear()
        if (file.exists()) file.delete()
        Log.d(TAG, "Cookies cleared")
    }

    private fun loadFromDisk() {
        if (!file.exists()) return
        try {
            val now = System.currentTimeMillis()
            val lines = file.readLines()
            for (line in lines) {
                val parts = line.split("\t")
                if (parts.size >= 6) {
                    val host = parts[0]
                    val name = parts[1]
                    val value = parts[2]
                    val domain = parts[3]
                    val path = parts[4]
                    val expiresAt = parts[5].toLongOrNull() ?: 0L
                    
                    if (expiresAt > now || expiresAt <= 0L) {
                        val builder = Cookie.Builder()
                            .name(name)
                            .value(value)
                            .path(path)
                        
                        if (domain.startsWith(".")) {
                            builder.domain(domain.removePrefix("."))
                        } else {
                            builder.hostOnlyDomain(domain)
                        }
                        
                        if (expiresAt > 0) builder.expiresAt(expiresAt)
                        
                        try {
                            cookies.add(builder.build())
                        } catch (e: Exception) {
                            Log.e(TAG, "Error building cookie $name: ${e.message}")
                        }
                    }
                }
            }
            Log.d(TAG, "Loaded ${cookies.size} cookies from disk")
        } catch (e: Exception) {
            Log.e(TAG, "Error loading cookies: ${e.message}")
        }
    }

    private fun saveToDisk() {
        try {
            val now = System.currentTimeMillis()
            val lines = cookies.filter { it.persistent && it.expiresAt > now }
                .map { "${it.domain}\t${it.name}\t${it.value}\t${it.domain}\t${it.path}\t${it.expiresAt}" }
            file.writeText(lines.joinToString("\n"))
        } catch (e: Exception) {
            Log.e(TAG, "Error saving cookies: ${e.message}")
        }
    }
}
