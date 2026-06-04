package com.example.cypherlink.features.chat

import com.example.cypherlink.mvi.UiEffect
import com.example.cypherlink.mvi.UiIntent
import com.example.cypherlink.mvi.UiState

enum class MessageType { TEXT, FILE, SYSTEM }

data class ChatMessage(
    val sender: String,
    val text: String,
    val timestamp: Long,
    val isFromMe: Boolean,
    val type: MessageType = MessageType.TEXT,
    val fileName: String? = null,
    val fileSize: String? = null,
    val localPath: String? = null // Store path instead of raw data to prevent UI lag
)

data class ChatState(
    val host: String = "",
    val port: Int = 8080,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val errorMessage: String? = null,
    val peerCount: Int = 0
) : UiState

sealed interface ChatIntent : UiIntent {
    data class Connect(val host: String, val port: Int) : ChatIntent
    data class UpdateInput(val text: String) : ChatIntent
    object SendMessage : ChatIntent
    object Disconnect : ChatIntent
    object PickFile : ChatIntent
    data class OpenFile(val path: String) : ChatIntent
    data class SaveFile(val path: String) : ChatIntent
}

sealed interface ChatEffect : UiEffect {
    object NavigateBack : ChatEffect
    data class ShowError(val message: String) : ChatEffect
}
