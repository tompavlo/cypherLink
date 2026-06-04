package com.example.cypherlink.features.host

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import io.github.aakira.napier.Napier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.cypherlink.ui.components.QrCodeImage
import com.example.cypherlink.ui.theme.*

@Composable
fun HostDashboardScreen(
    viewModel: HostViewModel,
    onDiscoveryClick: () -> Unit,
    onChatsClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    if (state.showQrCode) {
        Dialog(onDismissRequest = { viewModel.sendIntent(HostIntent.ToggleQrCode) }) {
            GlassBox(
                modifier = Modifier.size(300.dp),
                cornerRadius = 24.dp
            ) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    QrCodeImage(
                        content = "${state.localIp}:${state.port}",
                        color = Color.White,
                        backgroundColor = Color.Transparent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            DashboardBottomNavigation(
                currentScreen = "dashboard",
                onDiscoveryClick = onDiscoveryClick,
                onChatsClick = onChatsClick,
                onDashboardClick = {}
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            DashboardHeader(onQrClick = { viewModel.sendIntent(HostIntent.ToggleQrCode) })

            ConnectivityToast(state.nodeId, state.localIp, state.port)

            Spacer(Modifier.height(24.dp))

            HostingStatusCard(state)

            Spacer(Modifier.height(32.dp))

            ActivePeersSection(state.activePeers, viewModel)

            Spacer(Modifier.weight(1f))

            StopHostingButton { viewModel.sendIntent(HostIntent.StopHosting) }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DashboardHeader(onQrClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onQrClick) {
            Icon(
                imageVector = Icons.Default.QrCode,
                contentDescription = "Show QR Code",
                tint = ElectricBlue
            )
        }
        Text(
            "CipherLink",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
            color = OnSurface,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = {}) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = OnSurfaceVariant
            )
        }
    }
}

@Composable
private fun ConnectivityToast(nodeId: String, ip: String, port: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(Color.Black.copy(alpha = 0.3f))
            .border(0.5.dp, CyanNeon.copy(alpha = 0.3f), MaterialTheme.shapes.small)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Terminal,
                contentDescription = null,
                tint = CyanNeon,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "Node $nodeId initialized. Listening on $ip:$port...",
                style = MaterialTheme.typography.labelSmall,
                color = CyanNeon
            )
        }
    }
}

@Composable
private fun HostingStatusCard(state: HostState) {
    GlassBox(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        blurRadius = 20.dp,
        opacity = 0.08f
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlowingPip(CyanNeon)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Hosting Active",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Surface(
                    color = CyanNeon.copy(alpha = 0.1f),
                    shape = PillShape,
                    border = BorderStroke(0.5.dp, CyanNeon.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Podcasts, null, tint = CyanNeon, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Live", style = MaterialTheme.typography.labelSmall, color = CyanNeon)
                    }
                }
            }
            
            Text(
                "Your node is publicly accessible.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant
            )
            
            Spacer(Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem("PORT", state.port.toString(), Modifier.weight(1f))
                StatItem("LOCAL IP", state.localIp, Modifier.weight(1f))
            }
            
            Spacer(Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                StatItem("PEERS", "${state.connectedPeersCount} Connected", Modifier.weight(1f), color = ElectricBlue)
                StatItem("UPTIME", state.uptime, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, modifier: Modifier = Modifier, color: Color = OnSurface) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

@Composable
private fun ActivePeersSection(peers: List<Peer>, viewModel: HostViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Active Peers (${peers.size})",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 18.sp),
                color = OnSurface,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { viewModel.sendIntent(HostIntent.RefreshPeers) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                }
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        if (peers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Text("Waiting for peers to join...", color = OnSurfaceVariant.copy(alpha = 0.5f))
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                peers.forEach { peer ->
                    PeerItem(peer)
                }
            }
        }
    }
}

@Composable
private fun PeerItem(peer: Peer) {
    GlassBox(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        blurRadius = 12.dp,
        opacity = 0.05f
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Avatar with Glow
            Surface(
                modifier = Modifier.size(44.dp),
                shape = PillShape,
                color = Color.Black.copy(alpha = 0.3f),
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.4f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = when(peer.deviceType) {
                            DeviceType.MOBILE -> Icons.Default.Smartphone
                            DeviceType.DESKTOP -> Icons.Default.DesktopMac
                            DeviceType.ROUTER -> Icons.Default.Router
                        },
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = peer.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = peer.ip,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "${peer.ping} ping",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                SignalIndicator()
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Up: ${peer.uptime}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = OnSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun SignalIndicator() {
    Row(verticalAlignment = Alignment.Bottom) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 1.dp)
                    .width(3.dp)
                    .height((8 + index * 4).dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (index < 3) CyanNeon else OnSurfaceVariant.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
private fun StopHostingButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(0.5.dp, ErrorRed.copy(alpha = 0.3f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Cancel, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text("Stop Hosting", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GlowingPip(color: Color) {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(PillShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
private fun DashboardBottomNavigation(
    currentScreen: String,
    onDiscoveryClick: () -> Unit,
    onChatsClick: () -> Unit,
    onDashboardClick: () -> Unit
) {
    NavigationBar(
        containerColor = Obsidian,
        tonalElevation = 0.dp,
        modifier = Modifier.border(0.5.dp, OutlineVariant.copy(alpha = 0.3f), RectangleShape)
    ) {
        NavigationBarItem(
            selected = currentScreen == "discovery",
            onClick = onDiscoveryClick,
            icon = { Icon(Icons.Default.Explore, null) },
            label = { Text("Discovery", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = currentScreen == "chats",
            onClick = onChatsClick,
            icon = { Icon(Icons.Default.ChatBubbleOutline, null) },
            label = { Text("Chats", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
        NavigationBarItem(
            selected = currentScreen == "dashboard",
            onClick = onDashboardClick,
            icon = { Icon(Icons.Default.Storage, null) },
            label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ElectricBlue,
                selectedTextColor = ElectricBlue,
                indicatorColor = ElectricBlue.copy(alpha = 0.1f),
                unselectedIconColor = OnSurfaceVariant,
                unselectedTextColor = OnSurfaceVariant
            )
        )
    }
}
