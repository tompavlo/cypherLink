package com.example.cypherlink.features.discovery

import com.example.cypherlink.mvi.UiEffect
import com.example.cypherlink.mvi.UiIntent
import com.example.cypherlink.mvi.UiState
import com.example.cypherlink.network.DiscoveredService

data class DiscoveryState(
    val isSearching: Boolean = false,
    val showScanner: Boolean = false,
    val showManualIpDialog: Boolean = false,
    val manualIp: String = "",
    val discoveredServices: List<DiscoveredService> = emptyList(),
    val errorMessage: String? = null
) : UiState

sealed class DiscoveryIntent : UiIntent {
    object StartDiscovery : DiscoveryIntent()
    object StopDiscovery : DiscoveryIntent()
    object ToggleScanner : DiscoveryIntent()
    object ToggleManualIpDialog : DiscoveryIntent()
    data class UpdateManualIp(val ip: String) : DiscoveryIntent()
    data class ConnectToService(val service: DiscoveredService) : DiscoveryIntent()
    data class ScanResult(val result: String) : DiscoveryIntent()
}

sealed class DiscoveryEffect : UiEffect {
    data class NavigateToChat(val host: String, val port: Int, val isHost: Boolean) : DiscoveryEffect()
    data class ShowError(val message: String) : DiscoveryEffect()
}
