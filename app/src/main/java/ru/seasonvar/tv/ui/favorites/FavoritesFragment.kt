package ru.seasonvar.tv.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.seasonvar.tv.R
import ru.seasonvar.tv.SeasonvarApp
import ru.seasonvar.tv.ui.MainActivity
import ru.seasonvar.tv.ui.browse.SeriesCardAdapter

class FavoritesFragment : Fragment() {

    private var grid: RecyclerView? = null
    private var empty: View? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_favorites, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        grid = view.findViewById(R.id.favorites_grid)
        empty = view.findViewById(R.id.favorites_empty)
        grid?.layoutManager = GridLayoutManager(requireContext(), 5)
        bindList()
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.highlightSidebar(MainActivity.SidebarTab.FAVORITES)
        bindList()
    }

    private fun bindList() {
        val store = (requireContext().applicationContext as SeasonvarApp).favoritesStore
        val list = store.getAll()
        val g = grid ?: return
        if (list.isEmpty()) {
            empty?.visibility = View.VISIBLE
            g.visibility = View.GONE
        } else {
            empty?.visibility = View.GONE
            g.visibility = View.VISIBLE
            val adapter = SeriesCardAdapter(list) { item ->
                (activity as? MainActivity)?.showDetails(
                    item.id, item.title, item.posterUrl, item.playerUrl, item.url
                )
            }
            g.adapter = adapter
        }
    }
}
