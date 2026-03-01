package ru.seasonvar.tv

import android.app.Application
import ru.seasonvar.tv.data.repository.SeasonvarRepository
import java.io.File

class SeasonvarApp : Application() {

    val seasonvarRepository: SeasonvarRepository by lazy {
        SeasonvarRepository.create(File(filesDir, "seasonvar"))
    }
}
