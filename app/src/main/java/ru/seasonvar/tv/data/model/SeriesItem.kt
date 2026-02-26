package ru.seasonvar.tv.data.model

data class SeriesItem(
    val id: String,
    val url: String,
    val title: String,
    val season: Int,
    val episodeStr: String,
    val playerUrl: String,
    val posterUrl: String
)
