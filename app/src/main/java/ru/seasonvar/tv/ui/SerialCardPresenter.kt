package ru.seasonvar.tv.ui

import android.view.ViewGroup
import androidx.leanback.widget.ImageCardView
import androidx.leanback.widget.Presenter
import coil.dispose
import coil.load
import ru.seasonvar.tv.data.model.SeriesItem

class SerialCardPresenter : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val cardView = ImageCardView(parent.context).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            setMainImageDimensions(CARD_WIDTH, CARD_HEIGHT)
        }
        return ViewHolder(cardView)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any?) {
        val serial = item as? SeriesItem ?: return
        val cardView = viewHolder.view as ImageCardView
        cardView.titleText = serial.title
        
        val imageView = cardView.mainImageView
        if (imageView != null) {
            if (!serial.posterUrl.isNullOrEmpty()) {
                imageView.load(serial.posterUrl) {
                    crossfade(true)
                }
            } else {
                imageView.dispose()
                cardView.mainImage = null
            }
        }
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) {
        val cardView = viewHolder.view as ImageCardView
        cardView.mainImageView?.dispose()
        cardView.mainImage = null
    }

    companion object {
        private const val CARD_WIDTH = 313
        private const val CARD_HEIGHT = 176
    }
}
