package com.ressoclone.app.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ressoclone.app.data.repository.AuthResult
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.navigation.NavGraph.Companion.findStartDestination

@Composable
fun AuthScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val authState by viewModel.authState.collectAsState()
    val signInResult by viewModel.signInResult.collectAsState()

    if (authState.isAuthenticated && authState.user != null) {
        // Already signed in - navigate to home
        androidx.compose.runtime.LaunchedEffect(authState.isAuthenticated) {
            navController.navigate("home") {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Welcome to RessoClone",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Sign in to start listening",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Sign in anonymously
        Button(
            onClick = { viewModel.signInAnonymously() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(text = "Continue as Guest")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Or sign in with",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Google sign in (requires Google Sign-In client + ID token from Activity)
        OutlinedButton(
            onClick = { /* Configure GoogleSignInClient in Activity and pass idToken to viewModel.signInWithGoogle(idToken) */ },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(text = "Sign in with Google (configure google-services.json)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Facebook sign in (requires Facebook SDK setup)
        OutlinedButton(
            onClick = { /* Configure Facebook Login and pass accessToken to viewModel.signInWithFacebook(token) */ },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Text(text = "Sign in with Facebook (configure Facebook SDK)")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Sign in result
        signInResult?.let { result ->
            when {
                result.isSuccess -> {
                    Text(
                        text = "Signed in as ${result.data?.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                    )
                }
                result.error != null -> {
                    Text(
                        text = "Error: ${result.error}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
