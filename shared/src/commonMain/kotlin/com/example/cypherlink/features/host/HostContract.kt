package com.example.cypherlink.features.host

import com.example.cypherlink.mvi.UiEffect
import com.example.cypherlink.mvi.UiIntent
import com.example.cypherlink.mvi.UiState

data class Peer(
    val id: String,
    val name: String,
    val ip: String,
    val ping: String,
    val uptime: String,
    val deviceType: DeviceType
)

enum class DeviceType {
    MOBILE, DESKTOP, ROUTER
}

data class HostState(
    val isHosting: Boolean = false,
    val showQrCode: Boolean = false,
    val nodeId: String = "Alpha",
    val localIp: String = "0.0.0.0",
    val port: Int = 8080,
    val connectedPeersCount: Int = 0,
    val uptime: String = "00:00:00",
    val activePeers: List<Peer> = emptyList()
) : UiState

sealed class HostIntent : UiIntent {
    object StartHosting : HostIntent()
    object RefreshPeers : HostIntent()
    object StopHosting : HostIntent()
    object ToggleQrCode : HostIntent()
    data class PeerClick(val peer: Peer) : HostIntent()
}

sealed class HostEffect : UiEffect {
    object NavigateToWelcome : HostEffect()
    data class ShowError(val message: String) : HostEffect()
    object StartBackgroundService : HostEffect()
    object StopBackgroundService : HostEffect()
}
