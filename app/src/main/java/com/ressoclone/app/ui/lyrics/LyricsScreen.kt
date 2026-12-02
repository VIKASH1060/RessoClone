package com.ressoclone.app.ui.lyrics

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ressoclone.app.data.model.lyrics.LyricsSearchResult
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

@Composable
fun LyricsScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: LyricsViewModel = hiltViewModel()
) {
    val searchResults by viewModel.searchResults.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()
    val currentLyrics by viewModel.currentLyrics.collectAsState()
    val currentSongTitle by viewModel.currentSongTitle.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Search bar
        TextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                viewModel.searchSongs(it)
            },
            label = { Text(text = "Search Lyrics") },
            leadingIcon = {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, top = 16.dp),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )

        // Error
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, top = 8.dp)
            )
        }

        // Loading
        if (loading && searchResults.isEmpty()) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally).padding(top = 24.dp)
            )
        }

        // Search results OR current lyrics
        if (currentLyrics != null) {
            // Show current lyrics
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = currentSongTitle ?: "Lyrics",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = currentLyrics,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp).weight(1f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { viewModel.clear() }, modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(text = "Back to Search")
            }
        } else {
            // Show search results
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                if (searchResults.isEmpty() && searchQuery.isNotBlank() && !loading) {
                    item {
                        Text(
                            text = "No lyrics found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 32.dp).align(androidx.compose.ui.Alignment.CenterHorizontally)
                        )
                    }
                }
                items(searchResults) { result ->
                    LyricsResultRow(
                        result = result,
                        onClick = { viewModel.loadLyrics(result.id, result.title) }
                    )
                }
            }
        }
    }
}

@Composable
fun LyricsResultRow(
    result: LyricsSearchResult,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = result.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1
            )
            Text(
                text = result.primaryArtist.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        androidx.compose.material3.Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}
