package ru.seasonvar.tv.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import ru.seasonvar.tv.R
import ru.seasonvar.tv.ui.MainActivity

class SettingsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.highlightSidebar(MainActivity.SidebarTab.SETTINGS)
    }
}
