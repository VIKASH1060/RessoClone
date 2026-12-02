package com.ressoclone.app.data.repository

import com.ressoclone.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun signInAnonymously(): Flow<com.ressoclone.app.data.repository.AuthResult<User>>
    fun signInWithGoogle(idToken: String): Flow<com.ressoclone.app.data.repository.AuthResult<User>>
    fun signInWithFacebook(accessToken: String): Flow<com.ressoclone.app.data.repository.AuthResult<User>>
    fun signOut(): Flow<com.ressoclone.app.data.repository.AuthResult<Unit>>
    fun getCurrentUser(): Flow<User?>
    fun getAuthState(): Flow<com.ressoclone.app.data.repository.AuthState>
}

data class AuthState(
    val isAuthenticated: Boolean,
    val user: User?,
    val loading: Boolean
)

data class AuthResult<T>(
    val data: T?,
    val error: String?,
    val isSuccess: Boolean
)
