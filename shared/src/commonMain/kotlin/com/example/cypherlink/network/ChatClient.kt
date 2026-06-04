package com.example.cypherlink.network

import io.github.aakira.napier.Napier
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class ChatClient(private val client: HttpClient) {
    
    val myId = "Device-${(100..999).random()}"
    private var activeSession: DefaultClientWebSocketSession? = null
    private var isConnecting = false

    init {
        Napier.d("ChatClient: Initialized with ID: $myId")
    }

    suspend fun disconnect() {
        Napier.d("ChatClient: Explicit disconnect requested")
        activeSession?.close()
        activeSession = null
        isConnecting = false
    }

    fun connect(host: String, port: Int): Flow<ChatPacket> = flow {
        if (activeSession != null || isConnecting) {
            Napier.w("ChatClient: Connection already in progress or active, ignoring request")
            return@flow
        }

        isConnecting = true
        val url = "ws://$host:$port/chat"
        Napier.d("ChatClient: Attempting connection to $url")
        
        try {
            client.webSocket(url) {
                Napier.d("ChatClient: WebSocket raw connection established")
                activeSession = this
                isConnecting = false
                
                try {
                    for (frame in incoming) {
                        if (frame is Frame.Text) {
                            val text = frame.readText()
                            val packet = withContext(Dispatchers.Default) {
                                try {
                                    Json.decodeFromString<ChatPacket>(text)
                                } catch (e: Exception) {
                                    ChatPacket(senderId = "unknown", senderName = "Peer", message = text)
                                }
                            }
                            
                            if (packet.senderId != myId) {
                                emit(packet)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Napier.e("ChatClient: Error in frame processing loop", e)
                    throw e
                } finally {
                    activeSession = null
                    isConnecting = false
                    Napier.w("ChatClient: Session closed")
                }
            }
        } catch (e: Exception) {
            isConnecting = false
            throw e
        }
    }.retry(3) { e ->
        Napier.e("ChatClient: Connection failed, retrying...", e)
        kotlinx.coroutines.delay(2000)
        true
    }

    suspend fun sendChatMessage(message: String) {
        val packet = ChatPacket(
            senderId = myId,
            senderName = "Me",
            message = message,
            type = PacketType.TEXT,
            timestamp = com.example.cypherlink.platformTimeMillis()
        )
        sendMessageInternal(packet)
    }

    suspend fun sendFilePacket(name: String, size: String, data: String) {
        val packet = ChatPacket(
            senderId = myId,
            senderName = "Me",
            message = "Sent a file: $name",
            type = PacketType.FILE,
            fileName = name,
            fileSize = size,
            fileData = data,
            timestamp = com.example.cypherlink.platformTimeMillis()
        )
        sendMessageInternal(packet)
    }

    private suspend fun sendMessageInternal(packet: ChatPacket) {
        val session = activeSession
        if (session != null) {
            try {
                val json = withContext(Dispatchers.Default) {
                    Json.encodeToString(packet)
                }
                session.send(Frame.Text(json))
                Napier.d("ChatClient: Packet sent successfully")
            } catch (e: Exception) {
                Napier.e("ChatClient: Failed to send packet", e)
                throw e
            }
        } else {
            Napier.e("ChatClient: CANNOT SEND - No active session exists!")
            throw Exception("Not connected to host")
        }
    }
}
