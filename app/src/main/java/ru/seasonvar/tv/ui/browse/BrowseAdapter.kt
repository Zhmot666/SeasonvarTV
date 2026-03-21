package ru.seasonvar.tv.ui.browse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import ru.seasonvar.tv.R
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.model.SeriesItem

class BrowseAdapter(
    private var blocks: List<NewsBlock>,
    private val onItemClick: (SeriesItem) -> Unit
) : RecyclerView.Adapter<BrowseAdapter.BlockViewHolder>() {

    fun setBlocks(newBlocks: List<NewsBlock>) {
        blocks = newBlocks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlockViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_block_row, parent, false)
        return BlockViewHolder(v, onItemClick)
    }

    override fun onBindViewHolder(holder: BlockViewHolder, position: Int) {
        holder.bind(blocks[position])
    }

    override fun getItemCount() = blocks.size

    class BlockViewHolder(
        itemView: View,
        private val onItemClick: (SeriesItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.block_title)
        private val row: RecyclerView = itemView.findViewById(R.id.block_row)

        fun bind(block: NewsBlock) {
            title.text = block.date
            row.layoutManager = LinearLayoutManager(itemView.context, LinearLayoutManager.HORIZONTAL, false)
            row.adapter = SeriesCardAdapter(block.items, onItemClick)
        }
    }
}

class SeriesCardAdapter(
    private var items: List<SeriesItem>,
    private val onItemClick: (SeriesItem) -> Unit
) : RecyclerView.Adapter<SeriesCardAdapter.CardViewHolder>() {

    fun replaceItems(newItems: List<SeriesItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_series_card, parent, false)
        return CardViewHolder(v, onItemClick)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class CardViewHolder(
        itemView: View,
        private val onItemClick: (SeriesItem) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val poster: ImageView = itemView.findViewById(R.id.card_poster)
        private val title: TextView = itemView.findViewById(R.id.card_title)
        private val episode: TextView = itemView.findViewById(R.id.card_episode)

        fun bind(item: SeriesItem) {
            title.text = item.title
            episode.text = if (item.episodeStr.isNotEmpty()) "${item.season} сезон, ${item.episodeStr}" else ""
            poster.load(item.posterUrl) {
                error(ru.seasonvar.tv.R.drawable.ic_launcher_foreground)
            }
            itemView.setOnClickListener { onItemClick(item) }
            itemView.isFocusable = true
            itemView.isFocusableInTouchMode = true
        }
    }
}
