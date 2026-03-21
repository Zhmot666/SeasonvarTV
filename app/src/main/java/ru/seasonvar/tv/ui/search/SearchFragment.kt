package ru.seasonvar.tv.ui.search

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.seasonvar.tv.R
import ru.seasonvar.tv.data.model.SeriesItem
import ru.seasonvar.tv.ui.MainActivity
import ru.seasonvar.tv.ui.browse.SeriesCardAdapter

class SearchFragment : Fragment() {

    private val viewModel: SearchViewModel by viewModels { SearchViewModelFactory(requireContext()) }
    private var adapter: SeriesCardAdapter? = null
    private var allItems: List<SeriesItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_search, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val progress = view.findViewById<ProgressBar>(R.id.search_progress)
        val status = view.findViewById<TextView>(R.id.search_status)
        val grid = view.findViewById<RecyclerView>(R.id.search_grid)
        val input = view.findViewById<EditText>(R.id.search_input)

        val span = 5
        grid.layoutManager = GridLayoutManager(requireContext(), span)
        adapter = SeriesCardAdapter(emptyList()) { item ->
            (activity as? MainActivity)?.showDetails(
                item.id, item.title, item.posterUrl, item.playerUrl, item.url
            )
        }
        grid.adapter = adapter

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                applyFilter(s?.toString().orEmpty())
            }
        })

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            progress.visibility = if (loading) View.VISIBLE else View.GONE
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            if (err != null) {
                status.visibility = View.VISIBLE
                status.text = err
            } else {
                status.visibility = View.GONE
            }
        }
        viewModel.items.observe(viewLifecycleOwner) { list ->
            allItems = list
            applyFilter(input.text?.toString().orEmpty())
        }

        viewModel.loadCatalog()
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.highlightSidebar(MainActivity.SidebarTab.SEARCH)
    }

    private fun applyFilter(query: String) {
        val q = query.trim().lowercase()
        val filtered = when {
            q.length < 2 -> allItems
            else -> allItems.filter {
                it.title.lowercase().contains(q) ||
                    it.episodeStr.lowercase().contains(q)
            }
        }
        adapter?.replaceItems(filtered)
    }
}
