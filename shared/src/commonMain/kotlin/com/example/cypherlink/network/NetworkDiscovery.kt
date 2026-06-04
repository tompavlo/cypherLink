package com.example.cypherlink.network

import kotlinx.coroutines.flow.Flow

data class DiscoveredService(
    val name: String,
    val host: String,
    val port: Int
)

interface NetworkDiscovery {
    val discoveredServices: Flow<List<DiscoveredService>>
    
    fun startDiscovery()
    fun stopDiscovery()
    fun registerService(name: String, port: Int)
    fun unregisterService()
}
