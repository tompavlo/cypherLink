package com.example.cypherlink

import io.ktor.client.*

interface Platform {
    val name: String
    val networkDiscovery: com.example.cypherlink.network.NetworkDiscovery?
    val chatServer: com.example.cypherlink.network.ChatServer?
    val httpClient: HttpClient
    fun getLocalIpAddress(): String
    fun startBackgroundHosting()
    fun stopBackgroundHosting()
    fun pickFile(onFilePicked: (name: String, size: String, data: String) -> Unit)
    fun saveToCache(name: String, data: String): String 
    fun getMimeTypeFromFileName(fileName: String): String
    fun showNotification(title: String, message: String)
    fun openFile(path: String)
    fun saveToPublicGallery(path: String)
    fun saveAndOpenFile(name: String, data: String)
    fun saveFileToPublic(name: String, data: String)
}

expect fun platformTimeMillis(): Long

expect fun getPlatform(): Platform
