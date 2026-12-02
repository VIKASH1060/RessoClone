package com.ressoclone.app.ui.collab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.first

@HiltViewModel
class CollabViewModel @Inject constructor(
    private val collabRepository: CollabRepository
) : ViewModel() {

    private val _playlists = MutableStateFlow(emptyList<CollaborativePlaylist>())
    val playlists: StateFlow<List<CollaborativePlaylist>> = _playlists.asStateFlow()

    private val _shareLink = MutableStateFlow<ShareLink?>(null)
    val shareLink: StateFlow<ShareLink?> = _shareLink.asStateFlow()

    init {
        loadPlaylists()
    }

    fun loadPlaylists() {
        viewModelScope.launch {
            collabRepository.getCollaborativePlaylists().first().let { playlists ->
                _playlists.value = playlists
            }
        }
    }

    fun createPlaylist(name: String, isPrivate: Boolean) {
        viewModelScope.launch {
            collabRepository.createCollaborativePlaylist(name, isPrivate).first().let { playlist ->
                _playlists.value = _playlists.value + listOf(playlist)
            }
        }
    }

    fun generateShareLink(playlistId: String) {
        viewModelScope.launch {
            collabRepository.generateShareLink(playlistId).first().let { link ->
                _shareLink.value = link
            }
        }
    }

    fun togglePrivacy(playlistId: String, isPrivate: Boolean) {
        viewModelScope.launch {
            collabRepository.togglePrivacy(playlistId, isPrivate).first()
            loadPlaylists()
        }
    }

    fun joinPlaylist(shareLinkUrl: String) {
        viewModelScope.launch {
            collabRepository.joinPlaylist(shareLinkUrl).first().let { playlist ->
                _playlists.value = _playlists.value + listOf(playlist)
            }
        }
    }
}
