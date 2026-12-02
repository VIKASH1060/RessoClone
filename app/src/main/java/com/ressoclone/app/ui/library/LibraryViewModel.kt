package com.ressoclone.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.Playlist
import com.ressoclone.app.domain.usecase.GetCurrentUser
import com.ressoclone.app.domain.usecase.GetUserPlaylists
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getUserPlaylists: GetUserPlaylists,
    private val getCurrentUser: GetCurrentUser
) : ViewModel() {

    private val _playlists = MutableStateFlow(emptyList<Playlist>())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _currentUser = MutableStateFlow<com.ressoclone.app.data.model.User?>(null)
    val currentUser: StateFlow<com.ressoclone.app.data.model.User?> = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            getUserPlaylists.invoke().collect { playlists ->
                _playlists.value = playlists
            }
        }
        viewModelScope.launch {
            getCurrentUser.invoke().collect { user ->
                _currentUser.value = user
            }
        }
    }

    fun createPlaylist(name: String) {
        // placeholder - would call repository
    }
}
