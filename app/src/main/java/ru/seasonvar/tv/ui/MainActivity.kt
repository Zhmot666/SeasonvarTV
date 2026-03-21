package ru.seasonvar.tv.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentActivity
import ru.seasonvar.tv.R
import ru.seasonvar.tv.ui.browse.BrowseFragment
import ru.seasonvar.tv.ui.details.DetailsFragment
import ru.seasonvar.tv.ui.favorites.FavoritesFragment
import ru.seasonvar.tv.ui.login.LoginFragment
import ru.seasonvar.tv.ui.search.SearchFragment
import ru.seasonvar.tv.ui.settings.SettingsFragment

class MainActivity : FragmentActivity() {

    /** Нужно обновить каталог после успешного входа (интерфейс не обновлялся из-за потери setFragmentResult при replace). */
    var pendingRefreshAfterLogin: Boolean = false
        internal set

    private enum class NavTab {
        HOME, CATALOG, SEARCH, FAVORITES, SETTINGS
    }

    private val navViews: Array<View> by lazy {
        arrayOf(
            findViewById(R.id.nav_home),
            findViewById(R.id.nav_catalog),
            findViewById(R.id.nav_search),
            findViewById(R.id.nav_favorites),
            findViewById(R.id.nav_settings)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setupSidebar()
        if (savedInstanceState == null) {
            clearBackStack()
            showBrowse(BrowseFragment.MODE_HOME)
            selectNavUi(NavTab.HOME)
        } else {
            supportFragmentManager.executePendingTransactions()
            highlightForRestoredFragment()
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

    private fun setupSidebar() {
        findViewById<View>(R.id.nav_home).setOnClickListener {
            navigateRoot(NavTab.HOME) { showBrowse(BrowseFragment.MODE_HOME) }
        }
        findViewById<View>(R.id.nav_catalog).setOnClickListener {
            navigateRoot(NavTab.CATALOG) { showBrowse(BrowseFragment.MODE_CATALOG) }
        }
        findViewById<View>(R.id.nav_search).setOnClickListener {
            navigateRoot(NavTab.SEARCH) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, SearchFragment())
                    .commit()
            }
        }
        findViewById<View>(R.id.nav_favorites).setOnClickListener {
            navigateRoot(NavTab.FAVORITES) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, FavoritesFragment())
                    .commit()
            }
        }
        findViewById<View>(R.id.nav_settings).setOnClickListener {
            navigateRoot(NavTab.SETTINGS) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, SettingsFragment())
                    .commit()
            }
        }
    }

    private fun navigateRoot(tab: NavTab, show: () -> Unit) {
        clearBackStack()
        show()
        selectNavUi(tab)
    }

    private fun clearBackStack() {
        val fm = supportFragmentManager
        while (fm.backStackEntryCount > 0) {
            fm.popBackStackImmediate()
        }
    }

    private fun showBrowse(mode: String) {
        val f = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (f is BrowseFragment) {
            f.setSectionMode(mode)
        } else {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, BrowseFragment.newInstance(mode))
                .commit()
        }
    }

    private fun highlightForRestoredFragment() {
        when (val f = supportFragmentManager.findFragmentById(R.id.fragment_container)) {
            is BrowseFragment -> highlightSidebar(
                if (f.currentSectionMode() == BrowseFragment.MODE_CATALOG) SidebarTab.CATALOG
                else SidebarTab.HOME
            )
            is SearchFragment -> highlightSidebar(SidebarTab.SEARCH)
            is FavoritesFragment -> highlightSidebar(SidebarTab.FAVORITES)
            is SettingsFragment -> highlightSidebar(SidebarTab.SETTINGS)
            else -> { }
        }
    }

    private fun selectNavUi(tab: NavTab) {
        navViews.forEach { it.isSelected = false }
        when (tab) {
            NavTab.HOME -> navViews[0].isSelected = true
            NavTab.CATALOG -> navViews[1].isSelected = true
            NavTab.SEARCH -> navViews[2].isSelected = true
            NavTab.FAVORITES -> navViews[3].isSelected = true
            NavTab.SETTINGS -> navViews[4].isSelected = true
        }
    }

    enum class SidebarTab {
        HOME, CATALOG, SEARCH, FAVORITES, SETTINGS
    }

    /** Подсветка бокового меню (после «Назад» с деталей и т.п.). */
    fun highlightSidebar(tab: SidebarTab) {
        selectNavUi(
            when (tab) {
                SidebarTab.HOME -> NavTab.HOME
                SidebarTab.CATALOG -> NavTab.CATALOG
                SidebarTab.SEARCH -> NavTab.SEARCH
                SidebarTab.FAVORITES -> NavTab.FAVORITES
                SidebarTab.SETTINGS -> NavTab.SETTINGS
            }
        )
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

    /**
     * @param pageReferer URL страницы сериала на seasonvar (для заголовка Referer у angrycdn).
     */
    fun openPlayer(playerUrl: String, pageReferer: String? = null) {
        startActivity(Intent(this, ru.seasonvar.tv.player.PlayerActivity::class.java).apply {
            putExtra(ru.seasonvar.tv.player.PlayerActivity.EXTRA_PLAYER_URL, playerUrl)
            if (!pageReferer.isNullOrBlank()) {
                putExtra(ru.seasonvar.tv.player.PlayerActivity.EXTRA_PAGE_REFERER, pageReferer)
            }
        })
    }
}
