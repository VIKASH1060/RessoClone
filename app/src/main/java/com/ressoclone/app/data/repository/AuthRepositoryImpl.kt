package com.ressoclone.app.data.repository

import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.ressoclone.app.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.channels.awaitClose

class AuthRepositoryImpl(
    private val firebaseAuth: FirebaseAuth,
    private val scope: CoroutineScope
) : AuthRepository {

    override fun signInAnonymously(): Flow<AuthResult<User>> = callbackFlow {
        firebaseAuth.signInAnonymously().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val firebaseUser = task.result?.user
                if (firebaseUser != null) {
                    trySend(AuthResult(data = firebaseUser.toUser(), error = null, isSuccess = true))
                } else {
                    trySend(AuthResult(data = null, error = "No user returned", isSuccess = false))
                }
            } else {
                trySend(AuthResult(data = null, error = task.exception?.message, isSuccess = false))
            }
            close()
        }
        awaitClose {}
    }

    override fun signInWithGoogle(idToken: String): Flow<AuthResult<User>> = callbackFlow {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val firebaseUser = task.result?.user
                if (firebaseUser != null) {
                    trySend(AuthResult(data = firebaseUser.toUser(), error = null, isSuccess = true))
                } else {
                    trySend(AuthResult(data = null, error = "No user returned", isSuccess = false))
                }
            } else {
                trySend(AuthResult(data = null, error = task.exception?.message, isSuccess = false))
            }
            close()
        }
        awaitClose {}
    }

    override fun signInWithFacebook(accessToken: String): Flow<AuthResult<User>> = callbackFlow {
        val credential = FacebookAuthProvider.getCredential(accessToken)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val firebaseUser = task.result?.user
                if (firebaseUser != null) {
                    trySend(AuthResult(data = firebaseUser.toUser(), error = null, isSuccess = true))
                } else {
                    trySend(AuthResult(data = null, error = "No user returned", isSuccess = false))
                }
            } else {
                trySend(AuthResult(data = null, error = task.exception?.message, isSuccess = false))
            }
            close()
        }
        awaitClose {}
    }

    override fun signOut(): Flow<AuthResult<Unit>> = flow {
        firebaseAuth.signOut()
        emit(AuthResult(data = Unit, error = null, isSuccess = true))
    }

    override fun getCurrentUser(): Flow<User?> = flow {
        emit(firebaseAuth.currentUser?.toUser())
    }

    override fun getAuthState(): Flow<AuthState> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser?.toUser()
            trySend(AuthState(isAuthenticated = user != null, user = user, loading = false))
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }.stateIn(
        scope,
        SharingStarted.WhileSubscribed(5000),
        AuthState(
            isAuthenticated = firebaseAuth.currentUser != null,
            user = firebaseAuth.currentUser?.toUser(),
            loading = false
        )
    )

    private fun com.google.firebase.auth.FirebaseUser.toUser(): User = User(
        id = uid,
        displayName = displayName ?: "User",
        email = email,
        avatarUrl = photoUrl?.toString(),
        isPremium = false
    )
}
