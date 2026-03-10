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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_browse, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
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
        view.findViewById<View>(R.id.btn_refresh).setOnClickListener { viewModel.refresh() }
        val loginBtn = view.findViewById<android.widget.ImageButton>(R.id.btn_login)
        val hintLoginLatest = view.findViewById<TextView>(R.id.hint_login_latest)
        viewModel.loggedIn.observe(viewLifecycleOwner) { logged ->
            loginBtn.contentDescription = if (logged) getString(R.string.logout) else getString(R.string.login)
            hintLoginLatest.visibility = if (logged) View.GONE else View.VISIBLE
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
                if (viewModel.errorMessage.value == null) status.text = getString(R.string.error_network)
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
        ) { _, _ -> viewModel.refresh() }
        viewModel.refresh()
    }

    override fun onResume() {
        super.onResume()
        val main = activity as? MainActivity ?: return
        if (main.pendingRefreshAfterLogin) {
            main.pendingRefreshAfterLogin = false
            viewModel.refresh()
        }
    }
}
