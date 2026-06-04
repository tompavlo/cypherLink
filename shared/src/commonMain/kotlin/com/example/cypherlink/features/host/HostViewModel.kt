package com.example.cypherlink.features.host

import com.example.cypherlink.mvi.BaseViewModel
import com.example.cypherlink.network.ChatServer
import com.example.cypherlink.network.NetworkDiscovery
import com.example.cypherlink.platformTimeMillis
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class HostViewModel(
    private val networkDiscovery: NetworkDiscovery,
    private val chatServer: ChatServer?,
    private val localIpAddress: String
) : BaseViewModel<HostState, HostIntent, HostEffect>() {

    private var startTimeMillis: Long = 0L
    private var uptimeJob: Job? = null

    init {
        // Update state with real IP
        setState { copy(localIp = localIpAddress) }

        // Track real peers
        chatServer?.peerConnections?.onEach { ips ->
            Napier.d("DEBUG_UI: ViewModel received list of size ${ips.size}: $ips")
            setState { 
                copy(
                    connectedPeersCount = ips.size,
                    activePeers = ips.mapIndexed { index, ip ->
                        Peer(
                            id = "peer-$index-$ip",
                            name = "Guest Node ${index + 1}",
                            ip = ip,
                            ping = "${(10..50).random()}ms",
                            uptime = "active",
                            deviceType = DeviceType.MOBILE
                        )
                    }
                ) 
            }
        }?.launchIn(scope)
    }

    override fun createInitialState(): HostState = HostState()

    override suspend fun handleIntent(intent: HostIntent) {
        when (intent) {
            HostIntent.StartHosting -> {
                if (uiState.value.isHosting) return
                
                Napier.d("HostViewModel: Explicitly starting host session")
                startTimeMillis = platformTimeMillis()
                startUptimeCounter()

                scope.launch {
                    chatServer?.start(8080)
                    // Unified naming to match HostingService
                    networkDiscovery.registerService("CypherLink Mesh", 8080)
                    setState { copy(isHosting = true) }
                    setEffect(HostEffect.StartBackgroundService)
                }
            }
            HostIntent.RefreshPeers -> {
                scope.launch {
                    chatServer?.start(8080)
                }
            }
            HostIntent.StopHosting -> {
                Napier.d("HostViewModel: Stopping host session")
                stopUptimeCounter()
                networkDiscovery.unregisterService()
                chatServer?.stop()
                setState { copy(isHosting = false, uptime = "00:00:00") }
                setEffect(HostEffect.StopBackgroundService)
                setEffect(HostEffect.NavigateToWelcome)
            }
            HostIntent.ToggleQrCode -> {
                setState { copy(showQrCode = !showQrCode) }
            }
            is HostIntent.PeerClick -> {
                // Peer interaction logic
            }
        }
    }

    private fun startUptimeCounter() {
        uptimeJob?.cancel()
        uptimeJob = scope.launch {
            while (isActive) {
                val current = platformTimeMillis()
                val elapsed = if (startTimeMillis > 0) current - startTimeMillis else 0L
                val formatted = formatDuration(elapsed)
                setState { copy(uptime = formatted) }
                delay(1000)
            }
        }
    }

    private fun stopUptimeCounter() {
        uptimeJob?.cancel()
        uptimeJob = null
        startTimeMillis = 0L
    }

    private fun formatDuration(millis: Long): String {
        if (millis < 0) return "00:00:00"
        val totalSeconds = millis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600
        return "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}
