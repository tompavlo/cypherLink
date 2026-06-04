package com.example.cypherlink.network

import io.ktor.server.engine.*
import io.ktor.server.cio.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import io.ktor.server.application.*
import io.github.aakira.napier.Napier
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import io.ktor.server.plugins.origin
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

class AndroidChatServer : ChatServer {
    private var server: EmbeddedServer<CIOApplicationEngine, CIOApplicationEngine.Configuration>? = null
    private val connections = CopyOnWriteArrayList<WebSocketServerSession>()
    
    private val _peerConnections = MutableStateFlow<List<String>>(emptyList())
    override val peerConnections = _peerConnections.asStateFlow()

    private fun updatePeerList() {
        val ips = connections.map { session ->
            try {
                session.call.request.origin.remoteHost
            } catch (e: Exception) {
                "Guest-Node"
            }
        }.filter { it != "localhost" && it != "127.0.0.1" }
        
        _peerConnections.value = ips
    }

    override fun start(port: Int) {
        if (server != null) return

        Napier.d("ChatServer: Starting on port $port")
        server = embeddedServer(CIO, port = port, host = "0.0.0.0") {
            install(WebSockets) {
                maxFrameSize = 100 * 1024 * 1024 
                masking = false 
                pingPeriod = 15.seconds
                timeout = 45.seconds
            }
            routing {
                webSocket("/chat") {
                    val remoteHost = try {
                        call.request.origin.remoteHost
                    } catch (e: Exception) {
                        "Remote-Peer"
                    }
                    
                    Napier.d("ChatServer: Incoming connection from $remoteHost")
                    connections.add(this)
                    updatePeerList()
                    
                    // HANDSHAKE: Confirm connection to client
                    try {
                        val confirmPacket = ChatPacket(
                            senderId = "SERVER",
                            senderName = "System",
                            message = "Mesh Link Established",
                            type = PacketType.SYSTEM,
                            isConnectionConfirmed = true,
                            onlinePeerCount = connections.size
                        )
                        send(Frame.Text(Json.encodeToString(confirmPacket)))
                        Napier.d("ChatServer: Handshake sent to $remoteHost")
                    } catch (e: Exception) {
                        Napier.e("ChatServer: Failed to send handshake", e)
                    }

                    try {
                        for (frame in incoming) {
                            if (frame is Frame.Text) {
                                val text = frame.readText()
                                withContext(Dispatchers.Default) {
                                    try {
                                        val packet = Json.decodeFromString<ChatPacket>(text)
                                        val broadcastPacket = packet.copy(onlinePeerCount = connections.size)
                                        val json = Json.encodeToString(ChatPacket.serializer(), broadcastPacket)
                                        
                                        // NON-BLOCKING BROADCAST
                                        connections.forEach { session ->
                                            if (session != this@webSocket) {
                                                launch {
                                                    try {
                                                        session.send(Frame.Text(json))
                                                    } catch (e: Exception) {
                                                        Napier.w("ChatServer: Failed to relay to a peer")
                                                    }
                                                }
                                            }
                                        }
                                    } catch (e: Exception) {
                                        // Fallback relay
                                        connections.forEach { session ->
                                            if (session != this@webSocket) {
                                                launch { session.send(Frame.Text(text)) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Napier.e("ChatServer: Loop error for $remoteHost", e)
                    } finally {
                        connections.remove(this)
                        updatePeerList()
                        Napier.w("ChatServer: Connection removed for $remoteHost")
                    }
                }
            }
        }.start(wait = false)
    }

    override fun stop() {
        server?.stop(1000, 1000)
        server = null
        connections.clear()
        _peerConnections.value = emptyList()
    }
}
