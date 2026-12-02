package com.ressoclone.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.ressoclone.app.data.model.Track
import com.ressoclone.app.ui.RessoTheme
import com.ressoclone.app.ui.player.PlayerScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.grid.items
import com.ressoclone.app.ui.BottomNavBar

@Composable
fun HomeScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val featuredTracks by viewModel.featuredTracks.collectAsState()
    val charts by viewModel.charts.collectAsState()
    val newReleases by viewModel.newReleases.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "For You") },
                actions = {
                    IconButton(onClick = {}) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    }
                    IconButton(onClick = {}) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Notifications,
                            contentDescription = "Notifications"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "home")
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Section: Featured
            item {
                SectionHeader(title = "Featured", onSeeAll = {})
            }
            item {
                HorizontalTrackList(
                    tracks = featuredTracks,
                    onTrackClick = { track ->
                        navController.navigate("player/${track.id}")
                    }
                )
            }

            // Section: Charts
            item {
                SectionHeader(title = "Charts", onSeeAll = {})
            }
            item {
                HorizontalTrackList(
                    tracks = charts,
                    onTrackClick = { track ->
                        navController.navigate("player/${track.id}")
                    }
                )
            }

            // Section: New Releases
            item {
                SectionHeader(title = "New Releases", onSeeAll = {})
            }
            item {
                HorizontalTrackList(
                    tracks = newReleases,
                    onTrackClick = { track ->
                        navController.navigate("player/${track.id}")
                    }
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onSeeAll) {
            Text(text = "See all")
        }
    }
}

@Composable
fun HorizontalTrackList(
    tracks: List<Track>,
    onTrackClick: (Track) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxWidth().height(260.dp)
    ) {
        items(tracks) { track ->
            TrackCard(
                track = track,
                onClick = { onTrackClick(track) }
            )
        }
    }
}

@Composable
fun TrackCard(
    track: Track,
    onClick: () -> Unit
) {
    val imagePainter = rememberAsyncImagePainter(
        request = ImageRequest.Builder(LocalContext.current)
            .data(track.coverUrl ?: "https://via.placeholder.com/300")
            .build()
    )

    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
            .width(140.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            AsyncImage(
                model = track.coverUrl ?: "https://via.placeholder.com/300",
                contentDescription = null,
                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
        }

        Text(
            text = track.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 8.dp).width(120.dp)
        )
        Text(
            text = track.artist,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
    }
}
