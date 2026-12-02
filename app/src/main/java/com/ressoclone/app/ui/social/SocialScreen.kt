package com.ressoclone.app.ui.social

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.ressoclone.app.ui.BottomNavBar

/**
 * Social & Contacts screen (feature 3):
 *  - sync device contacts to find friends
 *  - suggested friends with Follow/Following toggle
 *  - block / unblock users + blocked list
 */
@Composable
fun SocialScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: SocialViewModel = hiltViewModel()
) {
    val contacts by viewModel.contacts.collectAsState()
    val suggestedUsers by viewModel.suggestedUsers.collectAsState()
    val blockedUsers by viewModel.blockedUsers.collectAsState()
    val followedIds by viewModel.followedIds.collectAsState()

    var showPermissionDialog by remember { mutableStateOf(false) }
    var showBlockedDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val permissionGranted = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
    }

    val contactLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setSyncPermission(granted)
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            showPermissionDialog = true
        } else {
            viewModel.setSyncPermission(true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Social") },
                actions = {
                    IconButton(onClick = { showBlockedDialog = true }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Block,
                            contentDescription = "Blocked users"
                        )
                    }
                    IconButton(onClick = {
                        if (!permissionGranted) {
                            contactLauncher.launch(Manifest.permission.READ_CONTACTS)
                        } else {
                            viewModel.loadContacts()
                        }
                    }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Sync,
                            contentDescription = "Sync contacts"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "home")
        }
    ) { paddingValues ->
        if (showPermissionDialog) {
            SyncContactsDialog(
                onDismiss = { showPermissionDialog = false },
                onGrant = {
                    contactLauncher.launch(Manifest.permission.READ_CONTACTS)
                    showPermissionDialog = false
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Suggested friends
            item {
                Text(
                    text = "Suggested Friends",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            items(suggestedUsers) { user ->
                SuggestedUserRow(
                    user = user,
                    isFollowed = followedIds.contains(user.id),
                    onToggleFollow = { viewModel.toggleFollow(user) },
                    onBlock = { viewModel.blockUser(user.id) }
                )
            }

            // Contacts section
            item {
                Text(
                    text = "Contacts",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                )
            }
            if (!permissionGranted) {
                item {
                    Text(
                        text = "Sync contacts to find friends on RessoClone",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    )
                }
            } else if (contacts.isEmpty()) {
                item {
                    Text(
                        text = "No contacts found",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 24.dp)
                    )
                }
            } else {
                items(contacts) { contact ->
                    ContactRow(
                        contact = contact,
                        isBlocked = blockedUsers.contains(contact.id),
                        onBlock = { viewModel.blockUser(contact.id) },
                        onUnblock = { viewModel.unblockUser(contact.id) }
                    )
                }
            }
        }
    }

    if (showBlockedDialog) {
        BlockedUsersDialog(
            blockedUsers = blockedUsers,
            onUnblock = { viewModel.unblockUser(it) },
            onDismiss = { showBlockedDialog = false }
        )
    }
}

@Composable
private fun SuggestedUserRow(
    user: com.ressoclone.app.data.model.SocialUser,
    isFollowed: Boolean,
    onToggleFollow: () -> Unit,
    onBlock: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = user.displayName.first().uppercase(),
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = user.displayName, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${user.followersCount} followers",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isFollowed) {
            OutlinedButton(onClick = onToggleFollow) { Text(text = "Following") }
        } else {
            Button(onClick = onToggleFollow) { Text(text = "Follow") }
        }
        TextButton(onClick = onBlock) { Text(text = "Block") }
    }
}

@Composable
fun ContactRow(
    contact: Contact,
    isBlocked: Boolean,
    onBlock: () -> Unit,
    onUnblock: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = contact.name.firstOrNull()?.uppercase() ?: "?",
                modifier = Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = contact.name, style = MaterialTheme.typography.bodyMedium)
            if (contact.phoneNumber != null) {
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (isBlocked) {
            Button(onClick = onUnblock) { Text(text = "Unblock") }
        } else {
            Button(onClick = onBlock) { Text(text = "Block") }
        }
    }
}

@Composable
fun SyncContactsDialog(onDismiss: () -> Unit, onGrant: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Sync Contacts") },
        text = { Text(text = "Access your contacts to find friends on RessoClone") },
        confirmButton = { TextButton(onClick = onGrant) { Text(text = "Allow") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(text = "Not now") } }
    )
}

@Composable
fun BlockedUsersDialog(
    blockedUsers: List<String>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Blocked Users") },
        text = {
            if (blockedUsers.isEmpty()) {
                Text(text = "No blocked users")
            } else {
                Column {
                    blockedUsers.forEach { id ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "User $id",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { onUnblock(id) }) { Text(text = "Unblock") }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(text = "OK") } }
    )
}
