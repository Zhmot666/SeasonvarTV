package ru.seasonvar.tv.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentActivity
import ru.seasonvar.tv.R
import ru.seasonvar.tv.ui.browse.BrowseFragment
import ru.seasonvar.tv.ui.details.DetailsFragment
import ru.seasonvar.tv.ui.login.LoginFragment

class MainActivity : FragmentActivity() {

    /** Нужно обновить каталог после успешного входа (интерфейс не обновлялся из-за потери setFragmentResult при replace). */
    var pendingRefreshAfterLogin: Boolean = false
        internal set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, BrowseFragment())
                .commit()
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    fun showDetails(seriesId: String, title: String, posterUrl: String, playerUrl: String, seriesUrl: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, DetailsFragment.newInstance(seriesId, title, posterUrl, playerUrl, seriesUrl))
            .addToBackStack(null)
            .commit()
    }

    fun showLogin() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, LoginFragment())
            .addToBackStack(null)
            .commit()
    }

    fun openPlayer(playerUrl: String) {
        startActivity(Intent(this, ru.seasonvar.tv.player.PlayerActivity::class.java).apply {
            putExtra(ru.seasonvar.tv.player.PlayerActivity.EXTRA_PLAYER_URL, playerUrl)
        })
    }
}
