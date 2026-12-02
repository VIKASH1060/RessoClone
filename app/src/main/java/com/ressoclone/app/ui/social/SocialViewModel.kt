package com.ressoclone.app.ui.social

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.model.SocialUser
import com.ressoclone.app.domain.usecase.FollowUser
import com.ressoclone.app.domain.usecase.GetSocialUsers
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Social & Contacts (feature 3): contact sync, suggested friends,
 * follow/unfollow and the block list.
 */
@HiltViewModel
class SocialViewModel @Inject constructor(
    private val socialRepository: SocialRepository,
    private val getSocialUsers: GetSocialUsers,
    private val followUser: FollowUser
) : ViewModel() {

    private val _contacts = MutableStateFlow(emptyList<Contact>())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _suggestedUsers = MutableStateFlow(emptyList<SocialUser>())
    val suggestedUsers: StateFlow<List<SocialUser>> = _suggestedUsers.asStateFlow()

    private val _blockedUsers = MutableStateFlow(emptyList<String>())
    val blockedUsers: StateFlow<List<String>> = _blockedUsers.asStateFlow()

    private val _followedIds = MutableStateFlow(emptySet<String>())
    val followedIds: StateFlow<Set<String>> = _followedIds.asStateFlow()

    private var _syncPermissionGranted = false
    val syncPermissionGranted: Boolean
        get() = _syncPermissionGranted

    init {
        loadContacts()
        loadSuggestedUsers()
    }

    fun loadContacts() {
        viewModelScope.launch {
            socialRepository.getContacts().first().let { contacts ->
                _contacts.value = contacts
            }
        }
    }

    fun loadSuggestedUsers() {
        viewModelScope.launch {
            getSocialUsers.invoke().first().let { users ->
                _suggestedUsers.value = users
            }
        }
    }

    fun setSyncPermission(granted: Boolean) {
        _syncPermissionGranted = granted
        if (granted) loadContacts()
    }

    fun toggleFollow(user: SocialUser) {
        viewModelScope.launch {
            val followed = _followedIds.value
            if (followed.contains(user.id)) {
                _followedIds.value = followed - user.id
            } else {
                _followedIds.value = followed + user.id
                followUser.invoke(user.id).first()
            }
        }
    }

    fun blockUser(userId: String) {
        val current = _blockedUsers.value
        if (!current.contains(userId)) {
            _blockedUsers.value = current + listOf(userId)
        }
    }

    fun unblockUser(userId: String) {
        _blockedUsers.value = _blockedUsers.value.filter { it != userId }
    }

    fun isBlocked(userId: String): Boolean {
        return _blockedUsers.value.contains(userId)
    }
}
