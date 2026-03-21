package ru.seasonvar.tv.data.model

data class SeriesTranslation(
    val id: String,
    val label: String,
    val isSelected: Boolean
)

/**
 * Данные плеера со страницы сериала: пути bepl.txt по id озвучки и список переводов.
 */
data class SeriesPlayerMeta(
    val translations: List<SeriesTranslation>,
    /** id озвучки → относительный URL плейлиста */
    val playlistByTranslationId: Map<String, String>,
    val defaultTranslationId: String
)
