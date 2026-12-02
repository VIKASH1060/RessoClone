package com.ressoclone.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.domain.usecase.GetCharts
import com.ressoclone.app.domain.usecase.GetFeaturedTracks
import com.ressoclone.app.domain.usecase.GetNewReleases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getFeaturedTracks: GetFeaturedTracks,
    private val getCharts: GetCharts,
    private val getNewReleases: GetNewReleases
) : ViewModel() {

    private val _featuredTracks = MutableStateFlow(emptyList<Track>())
    val featuredTracks: StateFlow<List<Track>> = _featuredTracks.asStateFlow()

    private val _charts = MutableStateFlow(emptyList<Track>())
    val charts: StateFlow<List<Track>> = _charts.asStateFlow()

    private val _newReleases = MutableStateFlow(emptyList<Track>())
    val newReleases: StateFlow<List<Track>> = _newReleases.asStateFlow()

    init {
        viewModelScope.launch {
            getFeaturedTracks.invoke().collect { tracks ->
                _featuredTracks.value = tracks
            }
        }
        viewModelScope.launch {
            getCharts.invoke().collect { tracks ->
                _charts.value = tracks
            }
        }
        viewModelScope.launch {
            getNewReleases.invoke().collect { tracks ->
                _newReleases.value = tracks
            }
        }
    }
}
