package com.example.cypherlink.network

import kotlinx.coroutines.flow.StateFlow

interface ChatServer {
    val peerConnections: StateFlow<List<String>> // Stream of connected Peer IPs
    fun start(port: Int = 8080)
    fun stop()
}
