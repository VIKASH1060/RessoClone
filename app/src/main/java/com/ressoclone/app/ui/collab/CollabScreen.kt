package com.ressoclone.app.ui.collab

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ressoclone.app.ui.BottomNavBar
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Collaborative Playlists (feature 5):
 * create collaborative playlists, share via link or QR code, privacy toggle.
 */
@Composable
fun CollabScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: CollabViewModel = hiltViewModel()
) {
    val playlists by viewModel.playlists.collectAsState()
    val shareLink by viewModel.shareLink.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Collaborative Playlists") },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Add,
                            contentDescription = "Create playlist"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "library")
        }
    ) { paddingValues ->
        if (showCreateDialog) {
            CreateCollabPlaylistDialog(
                onDismiss = { showCreateDialog = false },
                onConfirm = { name, private ->
                    viewModel.createPlaylist(name, private)
                }
            )
        }

        if (showShareDialog && shareLink != null) {
            ShareLinkDialog(
                link = shareLink!!,
                onDismiss = { showShareDialog = false }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (playlists.isEmpty()) {
                Text(
                    text = "No collaborative playlists yet. Tap + to create one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(playlists) { playlist ->
                        CollabPlaylistRow(
                            playlist = playlist,
                            onClick = {
                                viewModel.generateShareLink(playlist.id)
                                showShareDialog = true
                            },
                            onTogglePrivacy = {
                                viewModel.togglePrivacy(playlist.id, !playlist.isPrivate)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CollabPlaylistRow(
    playlist: CollaborativePlaylist,
    onClick: () -> Unit,
    onTogglePrivacy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = if (playlist.isPrivate) {
                    androidx.compose.material.icons.Icons.Default.Lock
                } else {
                    androidx.compose.material.icons.Icons.Default.People
                },
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = playlist.name, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${playlist.collaboratorIds.size} collaborators • ${playlist.trackIds.size} tracks",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(onClick = onClick) { Text(text = "Share") }
        IconButton(onClick = onTogglePrivacy) {
            Icon(
                imageVector = if (playlist.isPrivate) {
                    androidx.compose.material.icons.Icons.Default.LockOpen
                } else {
                    androidx.compose.material.icons.Icons.Default.Public
                },
                contentDescription = if (playlist.isPrivate) "Make public" else "Make private"
            )
        }
    }
}

@Composable
fun CreateCollabPlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Create Collaborative Playlist") },
        text = {
            Column {
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(text = "Playlist name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isPrivate,
                        onCheckedChange = { isPrivate = it }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Private playlist", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) onConfirm(name, isPrivate)
                    onDismiss()
                }
            ) { Text(text = "Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = "Cancel") } }
    )
}

@Composable
fun ShareLinkDialog(
    link: ShareLink,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val qrBitmap = remember(link.qrCodeData) { generateQrBitmap(link.qrCodeData) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Share Playlist") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR code",
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(androidx.compose.ui.graphics.Color.White)
                            .padding(8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                Text(
                    text = link.url,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Expires in 7 days • Scan the QR code to join",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                clipboard.setText(AnnotatedString(link.url))
            }) { Text(text = "Copy Link") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = "Close") } }
    )
}

/** Renders a QR code bitmap with ZXing (no external image dependency). */
private fun generateQrBitmap(content: String): Bitmap? = try {
    val hints = mapOf(
        EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
        EncodeHintType.MARGIN to 1
    )
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512, hints)
    val width = matrix.width
    val height = matrix.height
    val pixels = IntArray(width * height) { i ->
        if (matrix[i / width, i % width]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    }
    Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
} catch (e: Exception) {
    null
}
