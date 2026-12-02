package com.ressoclone.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.domain.usecase.SearchTracks
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchTracks: SearchTracks
) : ViewModel() {

    private val _results = MutableStateFlow(emptyList<Track>())
    val results: StateFlow<List<Track>> = _results.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun setQuery(q: String) {
        _query.value = q
        if (q.isNotBlank()) {
            viewModelScope.launch {
                searchTracks.invoke(q).collect { tracks ->
                    _results.value = tracks
                }
            }
        } else {
            _results.value = emptyList()
        }
    }

    fun clear() {
        _query.value = ""
        _results.value = emptyList()
    }
}
