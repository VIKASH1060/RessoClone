package com.ressoclone.app.ui.lyrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.lyrics.LyricsSearchResult
import com.ressoclone.app.domain.usecase.GetLyrics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LyricsViewModel @Inject constructor(
    private val getLyrics: GetLyrics
) : ViewModel() {

    private val _searchResults = MutableStateFlow(emptyList<LyricsSearchResult>())
    val searchResults: StateFlow<List<LyricsSearchResult>> = _searchResults.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentLyrics = MutableStateFlow<String?>(null)
    val currentLyrics: StateFlow<String?> = _currentLyrics.asStateFlow()

    private val _currentSongTitle = MutableStateFlow<String?>(null)
    val currentSongTitle: StateFlow<String?> = _currentSongTitle.asStateFlow()

    fun searchSongs(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val results = getLyrics.searchSongs(query)
                _searchResults.value = results
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadLyrics(songId: Int, title: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _currentSongTitle.value = title
                val lyrics = getLyrics.getSongLyrics(songId)
                _currentLyrics.value = lyrics
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun clear() {
        _searchResults.value = emptyList()
        _currentLyrics.value = null
        _currentSongTitle.value = null
        _error.value = null
    }
}
