package ru.seasonvar.tv.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.seasonvar.tv.R
import ru.seasonvar.tv.SeasonvarApp
import ru.seasonvar.tv.data.api.SeasonvarParser
import ru.seasonvar.tv.data.model.SeriesDetailContent
import ru.seasonvar.tv.data.model.SeriesItem
import ru.seasonvar.tv.data.model.SeriesPlayerMeta
import ru.seasonvar.tv.data.repository.SeasonvarRepository
import ru.seasonvar.tv.ui.MainActivity

class DetailsFragment : Fragment() {

    private var fallbackPlayerUrl: String? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var episodesAdapter: EpisodesAdapter? = null
    private var cachedMeta: SeriesPlayerMeta? = null
    private var currentTranslationId: String? = null
    private var loadGeneration = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val seriesId = arguments?.getString(ARG_SERIES_ID) ?: return
        val title = arguments?.getString(ARG_TITLE) ?: ""
        val posterUrl = arguments?.getString(ARG_POSTER_URL) ?: ""
        fallbackPlayerUrl = arguments?.getString(ARG_PLAYER_URL)
        val seriesUrl = arguments?.getString(ARG_SERIES_URL) ?: return

        view.findViewById<TextView>(R.id.details_title).text = title
        view.findViewById<ImageView>(R.id.details_poster).load(posterUrl) {
            error(R.drawable.ic_launcher_foreground)
        }

        val watchBtn = view.findViewById<Button>(R.id.watch_btn)
        watchBtn.setOnClickListener {
            fallbackPlayerUrl?.let { url ->
                (activity as? MainActivity)?.openPlayer(url, seriesUrl)
            }
        }

        val episodesList = view.findViewById<RecyclerView>(R.id.episodes_list)
        episodesList.layoutManager = LinearLayoutManager(requireContext())
        episodesAdapter = EpisodesAdapter(emptyList()) { ep ->
            val url = SeasonvarParser.PLAYER_URL_TEMPLATE.format(ep.playerContentId)
            (activity as? MainActivity)?.openPlayer(url, seriesUrl)
        }
        episodesList.adapter = episodesAdapter

        val store = (requireContext().applicationContext as SeasonvarApp).favoritesStore
        val seriesItem = SeriesItem(
            id = seriesId,
            url = seriesUrl,
            title = title,
            season = 0,
            episodeStr = "",
            playerUrl = fallbackPlayerUrl ?: "",
            posterUrl = posterUrl
        )
        val favBtn = view.findViewById<ImageButton>(R.id.btn_favorite)
        fun syncFavoriteUi() {
            val on = store.isFavorite(seriesId)
            favBtn.contentDescription = getString(
                if (on) R.string.remove_favorite else R.string.add_favorite
            )
            val accent = ContextCompat.getColor(requireContext(), R.color.nav_primary)
            val muted = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            favBtn.clearColorFilter()
            if (on) favBtn.setColorFilter(accent) else favBtn.setColorFilter(muted)
        }
        syncFavoriteUi()
        favBtn.setOnClickListener {
            store.toggle(seriesItem)
            syncFavoriteUi()
        }

        val repo = (requireContext().applicationContext as SeasonvarApp).seasonvarRepository
        val progress = view.findViewById<ProgressBar>(R.id.episodes_progress)
        val emptyText = view.findViewById<TextView>(R.id.episodes_empty)
        val transScroll = view.findViewById<HorizontalScrollView>(R.id.translations_scroll)
        val transRow = view.findViewById<LinearLayout>(R.id.translations_row)

        scope.launch {
            progress.visibility = View.VISIBLE
            emptyText.visibility = View.VISIBLE
            emptyText.text = getString(R.string.episodes_loading_or_empty)
            episodesList.visibility = View.GONE
            watchBtn.visibility = View.GONE

            val content = withContext(Dispatchers.IO) {
                repo.loadSeriesDetailContent(seriesUrl).getOrNull()
            }
            progress.visibility = View.GONE

            if (content == null) {
                emptyText.visibility = View.VISIBLE
                emptyText.text = getString(R.string.error_network)
                showFallbackWatch(watchBtn, emptyText)
                return@launch
            }

            applyInfo(view, content)
            cachedMeta = content.playerMeta
            currentTranslationId = content.currentTranslationId

            if (content.episodes.isNotEmpty()) {
                emptyText.visibility = View.GONE
                episodesList.visibility = View.VISIBLE
                episodesAdapter?.replace(content.episodes)
                setupTranslations(transScroll, transRow, content.playerMeta, repo, view)
            } else if (content.playerMeta != null) {
                emptyText.visibility = View.VISIBLE
                emptyText.text = getString(R.string.episodes_unavailable)
                setupTranslations(transScroll, transRow, content.playerMeta, repo, view)
                showFallbackWatch(watchBtn, emptyText)
            } else {
                emptyText.visibility = View.GONE
                showFallbackWatch(watchBtn, emptyText)
            }
        }
    }

    private fun applyInfo(view: View, content: SeriesDetailContent) {
        val info = content.info
        view.findViewById<TextView>(R.id.details_meta).text = buildString {
            if (info.genre.isNotEmpty()) append("Жанр: ${info.genre}\n")
            if (info.country.isNotEmpty()) append("Страна: ${info.country}\n")
            if (info.year.isNotEmpty()) append("Год: ${info.year}\n")
            if (info.imdb.isNotEmpty()) append("IMDB: ${info.imdb}\n")
            if (info.kinopoisk.isNotEmpty()) append("КиноПоиск: ${info.kinopoisk}\n")
        }.trim()
        view.findViewById<TextView>(R.id.details_description).text = info.description
    }

    private fun showFallbackWatch(watchBtn: Button, emptyText: TextView) {
        if (!fallbackPlayerUrl.isNullOrBlank()) {
            watchBtn.visibility = View.VISIBLE
            if (episodesAdapter?.itemCount == 0) {
                emptyText.visibility = View.GONE
            }
        }
    }

    private fun setupTranslations(
        transScroll: HorizontalScrollView,
        transRow: LinearLayout,
        meta: SeriesPlayerMeta?,
        repo: SeasonvarRepository,
        rootView: View
    ) {
        transRow.removeAllViews()
        if (meta == null || meta.translations.size <= 1) {
            transScroll.visibility = View.GONE
            return
        }
        transScroll.visibility = View.VISIBLE
        val ctx = requireContext()
        val dp8 = (8 * resources.displayMetrics.density).toInt()
        for (t in meta.translations) {
            val btn = Button(ctx, null, android.R.attr.buttonStyleSmall).apply {
                text = t.label
                isFocusable = true
                isSelected = (t.id == currentTranslationId)
                setPadding(dp8 * 2, dp8, dp8 * 2, dp8)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp8 }
                setOnClickListener {
                    if (t.id == currentTranslationId) return@setOnClickListener
                    currentTranslationId = t.id
                    reloadEpisodesForTranslation(meta, t.id, repo, rootView)
                    for (i in 0 until transRow.childCount) {
                        (transRow.getChildAt(i) as? Button)?.isSelected =
                            (transRow.getChildAt(i).tag as? String) == t.id
                    }
                }
                tag = t.id
            }
            transRow.addView(btn)
        }
    }

    private fun reloadEpisodesForTranslation(
        meta: SeriesPlayerMeta,
        translationId: String,
        repo: SeasonvarRepository,
        rootView: View
    ) {
        val path = meta.playlistByTranslationId[translationId] ?: return
        val progress = rootView.findViewById<ProgressBar>(R.id.episodes_progress)
        val emptyText = rootView.findViewById<TextView>(R.id.episodes_empty)
        val episodesList = rootView.findViewById<RecyclerView>(R.id.episodes_list)
        val gen = ++loadGeneration
        progress.visibility = View.VISIBLE
        scope.launch {
            val eps = withContext(Dispatchers.IO) {
                repo.loadEpisodesForPlaylistPath(path).getOrNull()
            }
            if (gen != loadGeneration) return@launch
            progress.visibility = View.GONE
            if (eps.isNullOrEmpty()) {
                emptyText.visibility = View.VISIBLE
                emptyText.text = getString(R.string.error_network)
                episodesList.visibility = View.GONE
            } else {
                emptyText.visibility = View.GONE
                episodesList.visibility = View.VISIBLE
                episodesAdapter?.replace(eps)
            }
        }
    }

    companion object {
        private const val ARG_SERIES_ID = "series_id"
        private const val ARG_TITLE = "title"
        private const val ARG_POSTER_URL = "poster_url"
        private const val ARG_PLAYER_URL = "player_url"
        private const val ARG_SERIES_URL = "series_url"

        fun newInstance(
            seriesId: String,
            title: String,
            posterUrl: String,
            playerUrl: String,
            seriesUrl: String
        ): DetailsFragment {
            return DetailsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_SERIES_ID, seriesId)
                    putString(ARG_TITLE, title)
                    putString(ARG_POSTER_URL, posterUrl)
                    putString(ARG_PLAYER_URL, playerUrl)
                    putString(ARG_SERIES_URL, seriesUrl)
                }
            }
        }
    }
}
