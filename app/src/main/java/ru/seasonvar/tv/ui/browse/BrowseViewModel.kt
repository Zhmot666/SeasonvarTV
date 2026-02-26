package ru.seasonvar.tv.ui.browse

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.seasonvar.tv.data.model.NewsBlock
import ru.seasonvar.tv.data.repository.SeasonvarRepository
import java.io.File

class BrowseViewModel(
    private val repository: SeasonvarRepository
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _blocks = MutableLiveData<List<NewsBlock>>(emptyList())
    val blocks: LiveData<List<NewsBlock>> = _blocks

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _loggedIn = MutableLiveData<Boolean>(false)
    val loggedIn: LiveData<Boolean> = _loggedIn

    fun refresh() {
        scope.launch {
            _blocks.value = emptyList()
            _errorMessage.value = null
            
            val mainResult = withContext(Dispatchers.IO) { repository.loadMainCatalog() }
            
            mainResult.fold(
                onSuccess = { pair ->
                    val (logged, main) = pair
                    _loggedIn.value = logged
                    
                    var result = main
                    if (logged) {
                        val resumeResult = withContext(Dispatchers.IO) { repository.loadResumeBlocks() }
                        val resume = resumeResult.getOrNull() ?: emptyList()
                        result = resume + main
                    }
                    
                    _blocks.value = result
                },
                onFailure = { e ->
                    val msg = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                    _errorMessage.value = msg
                    _blocks.value = emptyList()
                }
            )
        }
    }

    fun logout() {
        scope.launch {
            withContext(Dispatchers.IO) { repository.logout() }
            _loggedIn.value = false
            refresh()
        }
    }
}

class BrowseViewModelFactory(private val context: Context) : androidx.lifecycle.ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = SeasonvarRepository.create(File(context.applicationContext.filesDir, "seasonvar"))
        return BrowseViewModel(repo) as T
    }
}
