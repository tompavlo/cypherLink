package com.example.cypherlink.network

import kotlinx.serialization.Serializable

enum class PacketType { TEXT, FILE, SYSTEM }

@Serializable
data class ChatPacket(
    val senderId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long = 0L,
    val onlinePeerCount: Int = 0,
    val type: PacketType = PacketType.TEXT,
    val fileName: String? = null,
    val fileSize: String? = null,
    val fileData: String? = null,
    val isConnectionConfirmed: Boolean = false
)
