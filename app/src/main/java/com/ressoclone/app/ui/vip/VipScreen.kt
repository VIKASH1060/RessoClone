package com.ressoclone.app.ui.vip

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.ressoclone.app.ui.BottomNavBar

@Composable
fun VipScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: BillingViewModel = hiltViewModel()
) {
    val activity = LocalContext.current as? android.app.Activity
    val subscriptions by viewModel.subscriptions.collectAsState()
    val isPremium by viewModel.isPremium.collectAsState()
    val billingResult by viewModel.billingResult.collectAsState()

    if (isPremium) {
        PremiumSuccessScreen(navController = navController)
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Premium") },
                actions = {
                    IconButton(onClick = {}) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Info,
                            contentDescription = "Info"
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "vip")
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Go Premium",
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(top = 32.dp)
            )
            Text(
                text = "Unlock the full music experience",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            val features = listOf(
                Pair("Ad-free music", "Listen without interruptions"),
                Pair("Offline downloads", "Download songs and playlists"),
                Pair("High-quality audio", "Crystal clear sound"),
                Pair("Unlimited skips", "Skip as much as you want"),
                Pair("Play on demand", "Play any song, anytime")
            )

            features.forEach { (title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clickable(onClick = {}),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.align(alignment = androidx.compose.ui.Alignment.Center)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = title, style = MaterialTheme.typography.bodyMedium)
                        Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Subscription options
            Text(
                text = "Choose a plan",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            subscriptions.forEach { sku ->
                val price = sku.price ?: "N/A"
                val period = sku.subscriptionPeriod ?: "month"
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    onClick = { viewModel.purchase(sku, activity) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = when {
                                sku.sku?.contains("yearly") == true -> "Yearly Plan"
                                else -> "Monthly Plan"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "$price / $period",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cancel anytime",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Billing result
            billingResult?.let { result ->
                if (result.responseCode == com.android.billingclient.api.BillingClient.BillingResponseCode.OK) {
                    Text(
                        text = "Purchase successful!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp).align(androidx.compose.ui.Alignment.CenterHorizontally)
                    )
                } else if (result.responseCode == com.android.billingclient.api.BillingClient.BillingResponseCode.USER_CANCELED) {
                    Text(
                        text = "Purchase cancelled",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 16.dp).align(androidx.compose.ui.Alignment.CenterHorizontally)
                    )
                } else if (result.responseCode != com.android.billingclient.api.BillingClient.BillingResponseCode.OK) {
                    Text(
                        text = "Purchase failed: ${result.debugMessage}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 16.dp).align(androidx.compose.ui.Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumSuccessScreen(
    navController: androidx.navigation.compose.NavHostController
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        androidx.compose.material3.Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
            contentDescription = "Success",
            modifier = Modifier.size(64.dp).align(androidx.compose.ui.Alignment.CenterHorizontally),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Welcome to Premium!",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "You now have access to all premium features",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { navController.navigate("home") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Start Listening")
        }
    }
}
