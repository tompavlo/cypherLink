package com.example.cypherlink.features.discovery

import com.example.cypherlink.mvi.BaseViewModel
import com.example.cypherlink.network.NetworkDiscovery
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class DiscoveryViewModel(
    private val networkDiscovery: NetworkDiscovery
) : BaseViewModel<DiscoveryState, DiscoveryIntent, DiscoveryEffect>() {

    init {
        networkDiscovery.discoveredServices.onEach { services ->
            Napier.d("Discovery: UI updated with ${services.size} services")
            setState { copy(discoveredServices = services, isSearching = true) }
        }.launchIn(scope)
        
        // Start discovery on init
        networkDiscovery.startDiscovery()
    }

    override fun createInitialState(): DiscoveryState = DiscoveryState()

    override suspend fun handleIntent(intent: DiscoveryIntent) {
        when (intent) {
            DiscoveryIntent.StartDiscovery -> {
                Napier.d("Discovery: Manual scan triggered")
                networkDiscovery.startDiscovery()
                setState { copy(isSearching = true) }
            }
            DiscoveryIntent.StopDiscovery -> {
                networkDiscovery.stopDiscovery()
                setState { copy(isSearching = false) }
            }
            is DiscoveryIntent.ConnectToService -> {
                setEffect(DiscoveryEffect.NavigateToChat(intent.service.host, intent.service.port, false))
            }
            DiscoveryIntent.ToggleScanner -> {
                setState { copy(showScanner = !showScanner) }
            }
            DiscoveryIntent.ToggleManualIpDialog -> {
                setState { copy(showManualIpDialog = !showManualIpDialog) }
            }
            is DiscoveryIntent.UpdateManualIp -> {
                setState { copy(manualIp = intent.ip) }
            }
            is DiscoveryIntent.ScanResult -> {
                // Parse QR code result and navigate
                val parts = intent.result.split(":")
                if (parts.size == 2) {
                    setEffect(DiscoveryEffect.NavigateToChat(parts[0], parts[1].toIntOrNull() ?: 8080, false))
                }
            }
        }
    }
}
