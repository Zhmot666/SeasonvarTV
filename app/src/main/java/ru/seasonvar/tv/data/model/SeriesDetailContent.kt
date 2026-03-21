package ru.seasonvar.tv.data.model

/** Полные данные карточки сериала: описание + список серий (если страница отдала плейлист). */
data class SeriesDetailContent(
    val info: SeriesInfo,
    val playerMeta: SeriesPlayerMeta?,
    val episodes: List<SeriesEpisode>,
    val currentTranslationId: String?
)
