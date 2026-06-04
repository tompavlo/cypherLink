package com.example.cypherlink

import com.example.cypherlink.network.ChatServer
import com.example.cypherlink.network.NetworkDiscovery
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override val networkDiscovery: NetworkDiscovery? = null // TODO: Implement for JVM
    override val chatServer: ChatServer? = null // TODO: Implement for JVM
    override val httpClient: HttpClient = HttpClient {
        install(WebSockets)
    }

    override fun getLocalIpAddress(): String = "127.0.0.1" // TODO: Implement for JVM
    override fun startBackgroundHosting() {}
    override fun stopBackgroundHosting() {}
}

actual fun platformTimeMillis(): Long = System.currentTimeMillis()

actual fun getPlatform(): Platform = JVMPlatform()