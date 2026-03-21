package ru.seasonvar.tv.player

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import ru.seasonvar.tv.R
import ru.seasonvar.tv.SeasonvarApp

class PlayerActivity : FragmentActivity() {

    private var webView: WebView? = null
    private var errorText: TextView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)
        val wv = findViewById<WebView>(R.id.player_webview)
        errorText = findViewById(R.id.player_error_text)
        webView = wv

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        (application as SeasonvarApp).seasonvarRepository.syncCookiesForWebView(cm)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
            cm.flush()
        }

        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            javaScriptCanOpenWindowsAutomatically = true
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
            // Не подменяем на «Chrome 120»: на TV с WebView 84 это ломает совместимость.
        }

        val url = intent.getStringExtra(EXTRA_PLAYER_URL)
        val refererRaw = intent.getStringExtra(EXTRA_PAGE_REFERER)?.takeIf { it.isNotBlank() }
            ?: DEFAULT_REFERER
        val referer = if (refererRaw.startsWith("http")) refererRaw else "https://$refererRaw"

        if (url.isNullOrEmpty()) {
            finish()
            return
        }

        val refererHttp = referer.toHttpUrlOrNull()
        val origin = refererHttp?.let { "${it.scheme}://${it.host}" } ?: "https://seasonvar.ru"

        val headers = mapOf(
            "Referer" to referer,
            "Origin" to origin,
            "Accept-Language" to "ru-RU,ru;q=0.9,en;q=0.8",
        )

        wv.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                errorText?.visibility = View.GONE
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && request.isForMainFrame) {
                    showLoadError(error.description?.toString())
                }
            }

            @Suppress("DEPRECATION")
            override fun onReceivedError(
                view: WebView,
                errorCode: Int,
                description: String?,
                failingUrl: String?
            ) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                    showLoadError(description)
                }
            }
        }
        wv.webChromeClient = WebChromeClient()

        // Даём окну активности прикрепиться — меньше сбоев EGL/Surface на приставках.
        wv.post {
            wv.loadUrl(url, headers)
        }
    }

    private fun showLoadError(description: String?) {
        errorText?.text = buildString {
            append(getString(R.string.player_load_failed))
            if (!description.isNullOrBlank()) append("\n").append(description)
        }
        errorText?.visibility = View.VISIBLE
    }

    override fun onPause() {
        webView?.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView?.onResume()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_BACK -> {
                    if (webView?.canGoBack() == true) {
                        webView?.goBack()
                    } else {
                        finish()
                    }
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE,
                KeyEvent.KEYCODE_SPACE,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER -> {
                    runVideoJs(JS_TOGGLE_PLAY)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_MEDIA_REWIND -> {
                    runVideoJs(JS_SEEK_BACK)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                    runVideoJs(JS_SEEK_FORWARD)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    /** Выполняет JS для управления видео на странице (play/pause, перемотка). */
    private fun runVideoJs(script: String) {
        val wv = webView ?: return
        val js = """
            (function() {
                var v = document.querySelector('video');
                if (!v) {
                    var iframe = document.querySelector('iframe');
                    if (iframe && iframe.contentDocument) v = iframe.contentDocument.querySelector('video');
                }
                if (v) { $script }
            })();
        """.trimIndent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            wv.evaluateJavascript(js, null)
        }
    }

    companion object {
        const val EXTRA_PLAYER_URL = "player_url"
        /** Страница сериала на seasonvar — для Referer/Origin при запросе плеера. */
        const val EXTRA_PAGE_REFERER = "page_referer"

        private const val DEFAULT_REFERER = "https://seasonvar.ru/"

        private const val JS_TOGGLE_PLAY =
            "v.paused ? v.play() : v.pause();"
        private const val JS_SEEK_BACK =
            "v.currentTime = Math.max(0, v.currentTime - 10);"
        private const val JS_SEEK_FORWARD =
            "v.currentTime = Math.min(v.duration, v.currentTime + 10);"
    }
}
