package com.ressoclone.app.ui.snippets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.ressoclone.app.ui.BottomNavBar

@Composable
fun SnippetsScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: SnippetsViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Snippets") },
                actions = {}
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "home")
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Snippets",
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(top = 32.dp)
            )
            Text(
                text = "Short music videos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Placeholder snippet cards
            val snippets = listOf(
                SnippetItem("Snippet 1", "Artist 1", "https://via.placeholder.com/300x400"),
                SnippetItem("Snippet 2", "Artist 2", "https://via.placeholder.com/300x400"),
                SnippetItem("Snippet 3", "Artist 3", "https://via.placeholder.com/300x400")
            )

            snippets.forEach { snippet ->
                SnippetCard(snippet = snippet, onClick = {})
            }
        }
    }
}

@Composable
fun SnippetCard(
    snippet: SnippetItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            androidx.compose.material3.Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.PlayCircleFill,
                contentDescription = null,
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
                tint = androidx.compose.ui.graphics.Color.White
            )
        }
        Text(text = snippet.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
        Text(text = snippet.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

data class SnippetItem(val title: String, val artist: String, val thumbnailUrl: String)
