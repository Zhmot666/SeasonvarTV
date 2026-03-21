package ru.seasonvar.tv.ui.search

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.seasonvar.tv.SeasonvarApp
import ru.seasonvar.tv.data.model.SeriesItem
import ru.seasonvar.tv.data.repository.SeasonvarRepository

class SearchViewModel(
    private val repository: SeasonvarRepository
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _items = MutableLiveData<List<SeriesItem>>(emptyList())
    val items: LiveData<List<SeriesItem>> = _items

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun loadCatalog() {
        scope.launch {
            _loading.value = true
            _error.value = null
            val result = withContext(Dispatchers.IO) { repository.loadMainCatalog() }
            _loading.value = false
            result.fold(
                onSuccess = { (_, blocks) ->
                    _items.value = blocks.flatMap { it.items }.distinctBy { it.id }
                },
                onFailure = { e ->
                    _error.value = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                    _items.value = emptyList()
                }
            )
        }
    }
}

class SearchViewModelFactory(private val context: Context) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = (context.applicationContext as SeasonvarApp).seasonvarRepository
        return SearchViewModel(repo) as T
    }
}
