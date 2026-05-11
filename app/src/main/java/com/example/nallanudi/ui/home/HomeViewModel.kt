package com.example.nallanudi.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.nallanudi.data.local.WordEntity
import com.example.nallanudi.data.repository.WordRepository
import com.example.nallanudi.utils.Constants
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WordRepository.getInstance(application)

    private val queryFlow = MutableStateFlow("")
    private val subjectFlow = MutableStateFlow(Constants.SUBJECT_ALL)

    private val _wordOfDay = MutableLiveData<WordEntity?>()
    val wordOfDay: LiveData<WordEntity?> = _wordOfDay

    private val _loading = MutableLiveData(true)
    val loading: LiveData<Boolean> = _loading

    val words: LiveData<List<WordEntity>> = combine(
        queryFlow.debounce(120L),
        subjectFlow
    ) { query, subject ->
        query.trim() to subject
    }.flatMapLatest { (query, subject) ->
        if (query.isBlank()) {
            flow {
                emit(
                    repository.getRandomWordsBySubject(
                        subject = subject,
                        limit = Constants.MAX_SECTION_RANDOM_WORDS
                    )
                )
            }
        } else {
            repository.searchWords(query, subject)
        }
    }.asLiveData()

    init {
        viewModelScope.launch {
            repository.seedWordsIfRequired()
            _wordOfDay.value = repository.getWordOfDay()
            _loading.value = false
        }
    }

    fun updateQuery(query: String) {
        queryFlow.update { query.trim() }
    }

    fun updateSubject(subject: String) {
        subjectFlow.update { subject }
    }

    fun refreshWordOfDay() {
        viewModelScope.launch {
            _wordOfDay.value = repository.getWordOfDay()
        }
    }

    fun toggleSaved(word: WordEntity) {
        viewModelScope.launch {
            repository.setSaved(word.id, !word.isSaved)
            if (_wordOfDay.value?.id == word.id) {
                _wordOfDay.value = repository.getWordOfDay()
            }
        }
    }
}

class HomeViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
