package com.example.cypherlink

import com.example.cypherlink.network.ChatServer
import com.example.cypherlink.network.NetworkDiscovery
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import platform.UIKit.UIDevice
import kotlin.system.getTimeMillis

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override val networkDiscovery: NetworkDiscovery? = null // TODO: Implement for iOS
    override val chatServer: ChatServer? = null // TODO: Implement for iOS
    override val httpClient: HttpClient = HttpClient {
        install(WebSockets)
    }

    override fun getLocalIpAddress(): String = "127.0.0.1" // TODO: Implement for iOS
    override fun startBackgroundHosting() {}
    override fun stopBackgroundHosting() {}
}

actual fun platformTimeMillis(): Long = getTimeMillis()

actual fun getPlatform(): Platform = IOSPlatform()