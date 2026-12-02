package com.ressoclone.app.ui.download

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ressoclone.app.data.local.TrackEntity
import com.ressoclone.app.ui.RessoTheme
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import coil.compose.AsyncImage
import com.ressoclone.app.ui.BottomNavBar

@Composable
fun DownloadScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: DownloadViewModel = hiltViewModel()
) {
    val tracks by viewModel.downloadedTracks.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Downloads") },
                actions = {}
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "library")
        }
    ) { paddingValues ->
        if (tracks.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.DownloadDone,
                    contentDescription = "Downloads",
                    modifier = Modifier.size(64.dp).align(androidx.compose.ui.Alignment.CenterHorizontally),
                    tint = androidx.compose.ui.graphics.Color.LightGray
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "No downloads yet",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                )
                Text(
                    text = "Download songs to listen offline",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(paddingValues),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                items(tracks) { track ->
                    DownloadedTrackRow(
                        track = track,
                        onClick = {},
                        onDelete = {}
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadedTrackRow(
    track: TrackEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        AsyncImage(
            model = track.coverUrl ?: "https://via.placeholder.com/56",
            contentDescription = null,
            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)),
            contentScale = androidx.compose.ui.layout.ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1
            )
            Text(
                text = track.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = formatDuration(track.durationMs),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatDuration(ms: Long): String {
    val seconds = (ms / 1000) % 60
    val minutes = (ms / 1000) / 60
    return String.format("%02d:%02d", minutes, seconds)
}
