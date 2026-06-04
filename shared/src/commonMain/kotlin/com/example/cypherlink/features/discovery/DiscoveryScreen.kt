package com.example.cypherlink.features.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cypherlink.ui.theme.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.cypherlink.ui.components.QrCodeScanner

@Composable
fun DiscoveryScreen(
    viewModel: DiscoveryViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    if (state.showScanner) {
        Dialog(onDismissRequest = { viewModel.sendIntent(DiscoveryIntent.ToggleScanner) }) {
            Box(Modifier.size(400.dp).clip(RoundedCornerShape(24.dp))) {
                QrCodeScanner(
                    onResult = { viewModel.sendIntent(DiscoveryIntent.ScanResult(it)) }
                )
            }
        }
    }

    if (state.showManualIpDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.sendIntent(DiscoveryIntent.ToggleManualIpDialog) },
            title = { Text("Connect Manually") },
            text = {
                Column {
                    Text("Enter Host IP and Port (e.g. 192.168.1.42:8080)")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.manualIp,
                        onValueChange = { viewModel.sendIntent(DiscoveryIntent.UpdateManualIp(it)) },
                        placeholder = { Text("10.0.2.2:8080") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = { 
                    viewModel.sendIntent(DiscoveryIntent.ScanResult(state.manualIp))
                    viewModel.sendIntent(DiscoveryIntent.ToggleManualIpDialog)
                }) {
                    Text("Connect")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.sendIntent(DiscoveryIntent.ToggleManualIpDialog) }) {
                    Text("Cancel")
                }
            }
        )
    }

    KineticTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OnSurface
                        )
                    }
                    Text(
                        "Kinetic P2P",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(20.dp))

                // Discovery Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "AVAILABLE CHATS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    Switch(
                        checked = state.isSearching,
                        onCheckedChange = {
                            if (it) viewModel.sendIntent(DiscoveryIntent.StartDiscovery)
                            else viewModel.sendIntent(DiscoveryIntent.StopDiscovery)
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                GlassBox(
                    modifier = Modifier.fillMaxWidth().height(56.dp).clickable { viewModel.sendIntent(DiscoveryIntent.ToggleScanner) },
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.QrCodeScanner, null, tint = OnSurface)
                        Spacer(Modifier.width(8.dp))
                        Text("Scan QR to Join", color = OnSurface)
                    }
                }
                
                Spacer(Modifier.height(12.dp))

                TextButton(
                    onClick = { viewModel.sendIntent(DiscoveryIntent.ToggleManualIpDialog) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Or enter IP manually", color = OnSurfaceVariant)
                }

                Spacer(Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.discoveredServices) { service ->
                        ServiceItem(
                            name = service.name,
                            host = service.host,
                            onClick = { viewModel.sendIntent(DiscoveryIntent.ConnectToService(service)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceItem(name: String, host: String, onClick: () -> Unit) {
    GlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 16.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                host,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
