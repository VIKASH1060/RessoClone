package com.ressoclone.app.ui.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Forum
import com.ressoclone.app.ui.BottomNavBar
import com.ressoclone.app.ui.lockscreen.LockScreenActivity

@Composable
fun SettingsScreen(
    navController: androidx.navigation.compose.NavHostController
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings") },
                actions = {}
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "settings")
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            item {
                SectionHeader("Account")
            }
            item {
                SettingsRow(
                    title = "Profile",
                    subtitle = "Manage your profile",
                    icon = Icons.Default.Person,
                    onClick = {}
                )
            }
            item {
                SettingsRow(
                    title = "Storage",
                    subtitle = "Cache and downloads",
                    icon = Icons.Default.Storage,
                    onClick = { navController.navigate("downloads") }
                )
            }

            item {
                SectionHeader("Playback")
            }
            item {
                SettingsRow(
                    title = "Lock Screen",
                    subtitle = "Show player controls on the lock screen",
                    icon = Icons.Default.Lock,
                    onClick = {
                        context.startActivity(Intent(context, LockScreenActivity::class.java))
                    }
                )
            }
            item {
                SettingsRow(
                    title = "Explicit Content",
                    subtitle = "Filter explicit songs",
                    icon = Icons.Default.NotInterested,
                    onClick = {}
                )
            }

            item {
                SectionHeader("Social")
            }
            item {
                SettingsRow(
                    title = "Friends & Contacts",
                    subtitle = "Sync contacts, follow friends, block list",
                    icon = Icons.Default.People,
                    onClick = { navController.navigate("social") }
                )
            }
            item {
                SettingsRow(
                    title = "Messages",
                    subtitle = "Conversations with friends",
                    icon = Icons.Default.Forum,
                    onClick = { navController.navigate("messages") }
                )
            }
            item {
                SettingsRow(
                    title = "Collaborative Playlists",
                    subtitle = "Share playlists with friends",
                    icon = Icons.Default.PlaylistPlay,
                    onClick = { navController.navigate("collab") }
                )
            }

            item {
                SectionHeader("Preferences")
            }
            item {
                SettingsRow(
                    title = "Region",
                    subtitle = "Change your content region",
                    icon = Icons.Default.Language,
                    onClick = { navController.navigate("region") }
                )
            }

            item {
                SectionHeader("Legal")
            }
            item {
                SettingsRow(
                    title = "Privacy",
                    subtitle = "Privacy policy",
                    icon = Icons.Default.PrivacyTip,
                    onClick = {}
                )
            }
            item {
                SettingsRow(
                    title = "About",
                    subtitle = "Version 1.0.0",
                    icon = Icons.Default.Info,
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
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
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
