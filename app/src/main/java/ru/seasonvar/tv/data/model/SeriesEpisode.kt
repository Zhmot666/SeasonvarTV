package ru.seasonvar.tv.data.model

/** Одна серия на странице сезона (плеер: angrycdn.net/player/{playerContentId}/). */
data class SeriesEpisode(
    val number: Int,
    val title: String,
    val playerContentId: String
)
