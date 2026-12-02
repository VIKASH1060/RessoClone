package com.ressoclone.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ressoclone.app.ui.auth.AuthScreen
import com.ressoclone.app.ui.auth.AuthViewModel
import com.ressoclone.app.ui.collab.CollabScreen
import com.ressoclone.app.ui.download.DownloadScreen
import com.ressoclone.app.ui.home.HomeScreen
import com.ressoclone.app.ui.im.IMScreen
import com.ressoclone.app.ui.im.ConversationDetailScreen
import com.ressoclone.app.ui.library.LibraryScreen
import com.ressoclone.app.ui.player.PlayerScreen
import com.ressoclone.app.ui.podcast.PodcastDetailScreen
import com.ressoclone.app.ui.podcast.PodcastsScreen
import com.ressoclone.app.ui.region.RegionScreen
import com.ressoclone.app.ui.search.SearchScreen
import com.ressoclone.app.ui.settings.SettingsScreen
import com.ressoclone.app.ui.snippets.SnippetsScreen
import com.ressoclone.app.ui.social.CommentsScreen
import com.ressoclone.app.ui.social.SocialScreen
import com.ressoclone.app.ui.vip.VipScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Edge-to-edge: draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        // Deep link payload (from DeepLinkActivity)
        val deepLinkDestination = intent.getStringExtra("deep_link_destination")
        val deepLinkId = intent.getStringExtra("deep_link_id")

        setContent {
            RessoTheme {
                AppNavigator(deepLinkDestination = deepLinkDestination, deepLinkId = deepLinkId)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
fun AppNavigator(
    deepLinkDestination: String? = null,
    deepLinkId: String? = null
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()

    val authState by authViewModel.authState.collectAsState()

    val startDestination = if (authState.isAuthenticated) "home" else "auth"

    // Handle deep links once the nav graph exists
    LaunchedEffect(deepLinkDestination, authState.isAuthenticated) {
        if (deepLinkDestination != null && authState.isAuthenticated) {
            when (deepLinkDestination) {
                "player" -> navController.navigate("player/$deepLinkId")
                "podcasts" -> navController.navigate("podcast/$deepLinkId")
                "playlist" -> navController.navigate("collab")
                else -> navController.navigate("home")
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Auth
        composable("auth") {
            AuthScreen(navController = navController)
        }

        // App screens (require auth)
        composable("home") { HomeScreen(navController = navController) }
        composable("search") { SearchScreen(navController = navController) }
        composable("library") { LibraryScreen(navController = navController) }
        composable("downloads") { DownloadScreen(navController = navController) }
        composable("vip") { VipScreen(navController = navController) }
        composable("podcasts") { PodcastsScreen(navController = navController) }
        composable("snippets") { SnippetsScreen(navController = navController) }
        composable("social") { SocialScreen(navController = navController) }
        composable("settings") { SettingsScreen(navController = navController) }

        // Feature: Region selection
        composable("region") { RegionScreen(navController = navController) }

        // Feature: Collaborative playlists
        composable("collab") { CollabScreen(navController = navController) }

        // Feature: IM / in-app messaging
        composable("messages") { IMScreen(navController = navController) }
        composable("im/conversation/{conversationId}") { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId") ?: ""
            ConversationDetailScreen(
                conversationId = conversationId,
                navController = navController
            )
        }

        // Feature: Full podcasts (show detail with episodes)
        composable("podcast/{podcastId}") { backStackEntry ->
            val podcastId = backStackEntry.arguments?.getString("podcastId") ?: ""
            PodcastDetailScreen(
                podcastId = podcastId,
                navController = navController
            )
        }

        composable("comments/{trackId}") { backStackEntry ->
            val trackId = backStackEntry.arguments?.getString("trackId") ?: ""
            CommentsScreen(trackId = trackId, navController = navController)
        }
        composable("player/{trackId}") { backStackEntry ->
            val trackId = backStackEntry.arguments?.getString("trackId") ?: ""
            PlayerScreen(navController = navController, trackId = trackId)
        }
    }
}
