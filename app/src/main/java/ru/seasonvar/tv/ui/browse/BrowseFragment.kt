package ru.seasonvar.tv.ui.browse

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ru.seasonvar.tv.R
import ru.seasonvar.tv.ui.MainActivity
import ru.seasonvar.tv.ui.login.LoginFragment

class BrowseFragment : Fragment() {

    private val viewModel: BrowseViewModel by viewModels { BrowseViewModelFactory(requireContext()) }
    private var browseAdapter: BrowseAdapter? = null

    private var sectionMode: String = MODE_HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sectionMode = arguments?.getString(ARG_MODE) ?: MODE_HOME
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_browse, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyHeader(view)
        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val status = view.findViewById<TextView>(R.id.status_text)
        val list = view.findViewById<RecyclerView>(R.id.browse_list)
        list.layoutManager = LinearLayoutManager(requireContext())
        browseAdapter = BrowseAdapter(emptyList()) { item ->
            (activity as? MainActivity)?.showDetails(
                item.id, item.title, item.posterUrl, item.playerUrl, item.url
            )
        }
        list.adapter = browseAdapter
        view.findViewById<View>(R.id.btn_refresh).setOnClickListener {
            viewModel.refresh(sectionMode)
        }
        val loginBtn = view.findViewById<android.widget.ImageButton>(R.id.btn_login)
        val hintLoginLatest = view.findViewById<TextView>(R.id.hint_login_latest)
        viewModel.loggedIn.observe(viewLifecycleOwner) { logged ->
            loginBtn.contentDescription = if (logged) getString(R.string.logout) else getString(R.string.login)
            updateLoginHintVisibility(hintLoginLatest, logged)
        }
        loginBtn.setOnClickListener {
            if (viewModel.loggedIn.value == true) viewModel.logout() else (activity as? MainActivity)?.showLogin()
        }
        progress.visibility = View.VISIBLE
        status.text = getString(R.string.loading)
        viewModel.blocks.observe(viewLifecycleOwner) { blocks ->
            progress.visibility = View.GONE
            if (blocks.isEmpty()) {
                status.visibility = View.VISIBLE
                list.visibility = View.GONE
                if (viewModel.errorMessage.value == null) {
                    status.text = when {
                        sectionMode == MODE_CATALOG && viewModel.loggedIn.value != true ->
                            getString(R.string.catalog_login_required)
                        sectionMode == MODE_CATALOG ->
                            getString(R.string.catalog_empty_lists)
                        else -> getString(R.string.error_network)
                    }
                }
            } else {
                status.visibility = View.GONE
                list.visibility = View.VISIBLE
                browseAdapter?.setBlocks(blocks)
            }
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                status.visibility = View.VISIBLE
                status.text = getString(R.string.error_network) + ": " + msg
            }
        }
        parentFragmentManager.setFragmentResultListener(
            LoginFragment.KEY_LOGIN_SUCCESS,
            viewLifecycleOwner
        ) { _, _ -> viewModel.refresh(sectionMode) }
        viewModel.refresh(sectionMode)
    }

    override fun onResume() {
        super.onResume()
        val main = activity as? MainActivity ?: return
        if (main.pendingRefreshAfterLogin) {
            main.pendingRefreshAfterLogin = false
            viewModel.refresh(sectionMode)
        }
        main.highlightSidebar(
            if (sectionMode == MODE_CATALOG) MainActivity.SidebarTab.CATALOG
            else MainActivity.SidebarTab.HOME
        )
    }

    fun setSectionMode(mode: String) {
        sectionMode = mode
        view?.let { v ->
            applyHeader(v)
            v.findViewById<TextView>(R.id.hint_login_latest)?.let { hint ->
                updateLoginHintVisibility(hint, viewModel.loggedIn.value == true)
            }
            if (isAdded) viewModel.refresh(mode)
        }
    }

    fun currentSectionMode(): String = sectionMode

    private fun applyHeader(view: View) {
        val title = view.findViewById<TextView>(R.id.browse_page_title)
        val subtitle = view.findViewById<TextView>(R.id.browse_subtitle)
        val caption = view.findViewById<TextView>(R.id.browse_section_caption)
        when (sectionMode) {
            MODE_CATALOG -> {
                title.text = getString(R.string.nav_catalog)
                subtitle.visibility = View.GONE
                caption.text = getString(R.string.browse_section_catalog)
            }
            else -> {
                title.text = getString(R.string.nav_home)
                subtitle.visibility = View.VISIBLE
                subtitle.text = getString(R.string.browse_subtitle_home_feed)
                caption.text = getString(R.string.browse_section_home)
            }
        }
    }

    private fun updateLoginHintVisibility(hint: TextView, logged: Boolean) {
        hint.visibility = when {
            logged -> View.GONE
            sectionMode == MODE_CATALOG -> View.GONE
            else -> View.VISIBLE
        }
    }

    companion object {
        const val ARG_MODE = "browse_mode"
        const val MODE_HOME = "home"
        const val MODE_CATALOG = "catalog"

        fun newInstance(mode: String): BrowseFragment {
            return BrowseFragment().apply {
                arguments = Bundle().apply { putString(ARG_MODE, mode) }
            }
        }
    }
}
