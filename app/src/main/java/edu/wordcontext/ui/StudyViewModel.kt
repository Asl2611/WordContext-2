package edu.wordcontext.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.wordcontext.data.*
import edu.wordcontext.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.IOException
import org.json.JSONException

data class StudyState(val prefs: Preferences, val progress: List<Progress>, val lesson: Lesson?)
sealed interface Lookup {
    data object Idle : Lookup
    data class Loading(val word: String) : Lookup
    data class Found(val note: WordNote) : Lookup
    data class Message(val word: String, val text: String) : Lookup
}

class StudyViewModel(private val repo: StudyRepository) : ViewModel() {
    val state = combine(repo.preferences, repo.progress, repo.lesson, ::StudyState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    private val _lookup = MutableStateFlow<Lookup>(Lookup.Idle)
    val lookup = _lookup.asStateFlow()
    private var lookupJob: Job? = null
    private val _notice = MutableStateFlow<String?>(null)
    val notice = _notice.asStateFlow()

    fun dismiss() { _notice.value = null }

    private fun write(action: suspend () -> Unit) {
        viewModelScope.launch {
            try { action() }
            catch (e: android.database.SQLException) {
                _notice.value = "Your change could not be saved. Please try again."
            }
        }
    }

    fun start(review: Boolean, ready: () -> Unit) = write {
        if (repo.start(review)) ready() else _notice.value = "There are no words to review yet."
    }
    fun answer(lesson: Lesson, value: String) = write { repo.answer(lesson.token, lesson.position, value) }
    fun advance(lesson: Lesson) = write {
        clearLookup()
        repo.advance(lesson.token, lesson.position)
    }
    fun level(value: Level) = write { repo.changeLevel(value) }
    fun hints(value: Boolean) = write { repo.toggleHints(value) }
    fun erase() = write {
        clearLookup()
        repo.eraseLearningData()
        _notice.value = "Learning data erased."
    }

    fun clearLookup() {
        lookupJob?.cancel()
        _lookup.value = Lookup.Idle
    }

    fun lookup(item: Item) {
        clearLookup()
        lookupJob = viewModelScope.launch {
            _lookup.value = Lookup.Loading(item.answer)
            try {
                val note = repo.definition(item)
                _lookup.value = if (note != null) Lookup.Found(note)
                    else Lookup.Message(item.answer, "No matching entry. The course explanation is still available.")
            } catch (e: IOException) {
                _lookup.value = Lookup.Message(item.answer, "Dictionary unavailable. Keep practising offline or try again.")
            } catch (e: JSONException) {
                _lookup.value = Lookup.Message(item.answer, "The dictionary returned an unreadable entry. Try again later.")
            } catch (e: android.database.SQLException) {
                _lookup.value = Lookup.Message(item.answer, "Could not read or save this entry. Please try again.")
            }
        }
    }
}
