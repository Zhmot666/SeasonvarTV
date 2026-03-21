package ru.seasonvar.tv.ui.details

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.seasonvar.tv.R
import ru.seasonvar.tv.data.model.SeriesEpisode

class EpisodesAdapter(
    private var episodes: List<SeriesEpisode>,
    private val onEpisodeClick: (SeriesEpisode) -> Unit
) : RecyclerView.Adapter<EpisodesAdapter.Holder>() {

    fun replace(new: List<SeriesEpisode>) {
        episodes = new
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_episode_row, parent, false)
        return Holder(v, onEpisodeClick)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(episodes[position])
    }

    override fun getItemCount() = episodes.size

    class Holder(
        itemView: View,
        private val onEpisodeClick: (SeriesEpisode) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val num: TextView = itemView.findViewById(R.id.episode_num)
        private val title: TextView = itemView.findViewById(R.id.episode_title)

        fun bind(ep: SeriesEpisode) {
            num.text = ep.number.toString()
            title.text = ep.title
            itemView.setOnClickListener { onEpisodeClick(ep) }
        }
    }
}
