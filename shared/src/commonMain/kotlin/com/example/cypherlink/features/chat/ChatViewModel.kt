package com.example.cypherlink.features.chat

import com.example.cypherlink.getPlatform
import com.example.cypherlink.mvi.BaseViewModel
import com.example.cypherlink.network.ChatClient
import com.example.cypherlink.network.ChatPacket
import com.example.cypherlink.network.PacketType
import com.example.cypherlink.platformTimeMillis
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(
    private val chatClient: ChatClient
) : BaseViewModel<ChatState, ChatIntent, ChatEffect>() {

    private var connectionJob: kotlinx.coroutines.Job? = null
    private var lastActionTime: Long = 0L
    private var isChatScreenActive: Boolean = false

    fun setScreenActive(active: Boolean) {
        isChatScreenActive = active
    }

    override fun createInitialState(): ChatState = ChatState()

    override suspend fun handleIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.Connect -> {
                // Check if already in progress or connected
                if ((uiState.value.isConnected || uiState.value.isConnecting) && uiState.value.host == intent.host) return
                
                setState { copy(host = intent.host, port = intent.port, isConnecting = true, errorMessage = null) }
                connectToHost(intent.host, intent.port)
            }
            is ChatIntent.UpdateInput -> {
                setState { copy(inputText = intent.text) }
            }
            ChatIntent.SendMessage -> sendMessage()
            ChatIntent.Disconnect -> disconnectManually()
            ChatIntent.PickFile -> pickFile()
            is ChatIntent.OpenFile -> getPlatform().openFile(intent.path)
            is ChatIntent.SaveFile -> getPlatform().saveToPublicGallery(intent.path)
        }
    }

    private fun connectToHost(host: String, port: Int) {
        connectionJob?.cancel()
        connectionJob = scope.launch {
            try {
                chatClient.disconnect()
                
                chatClient.connect(host, port)
                    .onEach { packet ->
                        if (packet.senderId == chatClient.myId) return@onEach
                        
                        // Handle handshake and peer count
                        if (packet.isConnectionConfirmed || !uiState.value.isConnected) {
                            setState { copy(isConnected = true, isConnecting = false, errorMessage = null) }
                            if (packet.isConnectionConfirmed) {
                                setState { copy(peerCount = packet.onlinePeerCount) }
                                return@onEach
                            }
                        }

                        if (!isChatScreenActive) {
                            val content = if (packet.type == PacketType.FILE) "Sent a file: ${packet.fileName}" else packet.message
                            getPlatform().showNotification(packet.senderName, content)
                        }

                        // Background file caching
                        val localPath = if (packet.type == PacketType.FILE && packet.fileData != null) {
                            withContext(Dispatchers.Default) {
                                getPlatform().saveToCache(packet.fileName ?: "temp", packet.fileData)
                            }
                        } else null

                        val newMessage = ChatMessage(
                            sender = packet.senderName,
                            text = packet.message,
                            timestamp = packet.timestamp,
                            isFromMe = false,
                            type = when(packet.type) {
                                PacketType.FILE -> MessageType.FILE
                                PacketType.SYSTEM -> MessageType.SYSTEM
                                else -> MessageType.TEXT
                            },
                            fileName = packet.fileName,
                            fileSize = packet.fileSize,
                            localPath = localPath
                        )
                        
                        setState { 
                            copy(
                                messages = messages + newMessage,
                                peerCount = packet.onlinePeerCount
                            ) 
                        }
                    }
                    .catch { e ->
                        Napier.e("ChatViewModel: Connection stream error", e)
                        handleConnectionError("Link broken - Check Wi-Fi")
                    }
                    .launchIn(this)
            } catch (e: Exception) {
                Napier.e("ChatViewModel: Failed to connect to $host", e)
                handleConnectionError("Host unreachable")
            }
        }
    }

    private fun handleConnectionError(message: String) {
        setState { copy(isConnecting = false, isConnected = false, errorMessage = message) }
        setEffect(ChatEffect.ShowError(message))
    }

    private fun sendMessage() {
        val text = uiState.value.inputText
        if (text.isBlank()) return

        // Anti-duplicate protection (800ms debounce)
        val currentTime = platformTimeMillis()
        if (currentTime - lastActionTime < 800) return
        lastActionTime = currentTime

        scope.launch {
            try {
                chatClient.sendChatMessage(text)
                val myMessage = ChatMessage(
                    sender = "Me",
                    text = text,
                    timestamp = platformTimeMillis(),
                    isFromMe = true,
                    type = MessageType.TEXT
                )
                setState { copy(messages = messages + myMessage, inputText = "") }
            } catch (e: Exception) {
                setEffect(ChatEffect.ShowError("Message failed - No active link"))
            }
        }
    }

    private fun pickFile() {
        val currentTime = platformTimeMillis()
        if (currentTime - lastActionTime < 1500) return
        lastActionTime = currentTime

        getPlatform().pickFile { name, size, data ->
            scope.launch {
                try {
                    val localPath = withContext(Dispatchers.Default) {
                        getPlatform().saveToCache(name, data)
                    }

                    withContext(Dispatchers.Default) {
                        chatClient.sendFilePacket(name, size, data)
                    }
                    
                    val myFileMessage = ChatMessage(
                        sender = "Me",
                        text = "Sent a file: $name",
                        timestamp = platformTimeMillis(),
                        isFromMe = true,
                        type = MessageType.FILE,
                        fileName = name,
                        fileSize = size,
                        localPath = localPath
                    )
                    setState { copy(messages = messages + myFileMessage) }
                } catch (e: Exception) {
                    setEffect(ChatEffect.ShowError("File failed - Link broken"))
                }
            }
        }
    }

    private fun disconnectManually() {
        scope.launch {
            chatClient.disconnect()
            connectionJob?.cancel()
            setState { copy(isConnected = false, isConnecting = false) }
            setEffect(ChatEffect.NavigateBack)
        }
    }
}
