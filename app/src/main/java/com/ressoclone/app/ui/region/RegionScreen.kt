package com.ressoclone.app.ui.region

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.getValue
import com.ressoclone.app.ui.BottomNavBar

@Composable
fun RegionScreen(
    navController: androidx.navigation.compose.NavHostController,
    viewModel: RegionViewModel = hiltViewModel()
) {
    val regions by viewModel.regions.collectAsState()
    val selectedRegion by viewModel.selectedRegion.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Region") },
                actions = {}
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController, currentScreen = "settings")
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "Select your region",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
            items(regions) { region ->
                val isSelected = selectedRegion?.code == region.code
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = { viewModel.selectRegion(region) })
                        .padding(vertical = 12.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    Text(text = region.flag, style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(end = 12.dp))
                    Text(text = region.name, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    if (isSelected) {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
