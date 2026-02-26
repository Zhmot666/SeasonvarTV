package ru.seasonvar.tv.ui.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import coil.load
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.seasonvar.tv.R
import ru.seasonvar.tv.data.repository.SeasonvarRepository
import ru.seasonvar.tv.ui.MainActivity
import java.io.File

class DetailsFragment : Fragment() {

    private var playerUrl: String? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val seriesId = arguments?.getString(ARG_SERIES_ID) ?: return
        val title = arguments?.getString(ARG_TITLE) ?: ""
        val posterUrl = arguments?.getString(ARG_POSTER_URL) ?: ""
        playerUrl = arguments?.getString(ARG_PLAYER_URL)
        val seriesUrl = arguments?.getString(ARG_SERIES_URL) ?: return
        view.findViewById<TextView>(R.id.details_title).text = title
        view.findViewById<ImageView>(R.id.details_poster).load(posterUrl) {
            error(R.drawable.ic_launcher_foreground)
        }
        view.findViewById<Button>(R.id.watch_btn).setOnClickListener {
            playerUrl?.let { (activity as? MainActivity)?.openPlayer(it) }
        }
        view.findViewById<Button>(R.id.watch_btn).isFocusable = true
        val repo = SeasonvarRepository.create(File(requireContext().applicationContext.filesDir, "seasonvar"))
        scope.launch {
            val info = withContext(Dispatchers.IO) { repo.loadSeriesInfo(seriesUrl).getOrNull() }
            if (info != null) {
                view.findViewById<TextView>(R.id.details_meta).text = buildString {
                    if (info.genre.isNotEmpty()) append("Жанр: ${info.genre}\n")
                    if (info.country.isNotEmpty()) append("Страна: ${info.country}\n")
                    if (info.year.isNotEmpty()) append("Год: ${info.year}\n")
                    if (info.imdb.isNotEmpty()) append("IMDB: ${info.imdb}\n")
                    if (info.kinopoisk.isNotEmpty()) append("КиноПоиск: ${info.kinopoisk}\n")
                }.trim()
                view.findViewById<TextView>(R.id.details_description).text = info.description
            }
        }
    }

    companion object {
        private const val ARG_SERIES_ID = "series_id"
        private const val ARG_TITLE = "title"
        private const val ARG_POSTER_URL = "poster_url"
        private const val ARG_PLAYER_URL = "player_url"
        private const val ARG_SERIES_URL = "series_url"

        fun newInstance(seriesId: String, title: String, posterUrl: String, playerUrl: String, seriesUrl: String): DetailsFragment {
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
