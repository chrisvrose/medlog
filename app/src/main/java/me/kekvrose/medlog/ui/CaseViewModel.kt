package me.kekvrose.medlog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.kekvrose.medlog.data.Case
import me.kekvrose.medlog.data.CaseRepository
import me.kekvrose.medlog.data.MedlogDatabase
import me.kekvrose.medlog.data.TagCount
import java.util.UUID

class CaseViewModel(
    application: Application,
    internal val repository: CaseRepository,
) : AndroidViewModel(application) {

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(
                modelClass: Class<T>,
                extras: androidx.lifecycle.viewmodel.CreationExtras,
            ): T {
                val app = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val repo = CaseRepository(MedlogDatabase.getInstance(app).caseDao())
                return CaseViewModel(app, repo) as T
            }
        }
    }

    // null = no filter (show all)
    val activeTagFilter = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val cases: StateFlow<List<Case>> = activeTagFilter
        .flatMapLatest { tag ->
            if (tag == null) repository.getAllCases()
            else repository.getCasesByTag(tag)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tagCounts: StateFlow<List<TagCount>> = repository.getTagCounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setTagFilter(tag: String?) {
        activeTagFilter.value = tag
    }

    fun saveCase(case: Case) {
        viewModelScope.launch { repository.saveCase(case) }
    }

    fun deleteCase(case: Case) {
        viewModelScope.launch { repository.deleteCase(case) }
    }

    suspend fun getCaseById(id: UUID): Case? = repository.getCaseById(id)
}
