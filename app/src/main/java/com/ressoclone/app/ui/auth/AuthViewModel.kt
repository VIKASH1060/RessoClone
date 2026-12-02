package com.ressoclone.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ressoclone.app.data.repository.AuthRepository
import com.ressoclone.app.data.repository.AuthResult
import com.ressoclone.app.data.repository.AuthState
import com.ressoclone.app.data.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val authState: StateFlow<AuthState> = authRepository.getAuthState()
        .stateIn(
            viewModelScope,
            kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            AuthState(isAuthenticated = false, user = null, loading = true)
        )

    private val _signInResult = MutableStateFlow<AuthResult<User>?>(null)
    val signInResult: StateFlow<AuthResult<User>?> = _signInResult.asStateFlow()

    fun signInAnonymously() {
        viewModelScope.launch {
            authRepository.signInAnonymously().first().let { result ->
                _signInResult.value = result
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            authRepository.signInWithGoogle(idToken).first().let { result ->
                _signInResult.value = result
            }
        }
    }

    fun signInWithFacebook(accessToken: String) {
        viewModelScope.launch {
            authRepository.signInWithFacebook(accessToken).first().let { result ->
                _signInResult.value = result
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut().first()
        }
    }

    fun clearResult() {
        _signInResult.value = null
    }
}
