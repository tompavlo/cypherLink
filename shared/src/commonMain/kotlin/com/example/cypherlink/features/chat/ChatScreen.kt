package com.example.cypherlink.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cypherlink.getPlatform
import com.example.cypherlink.ui.components.FileBubble
import com.example.cypherlink.ui.components.ImageBubble
import com.example.cypherlink.ui.theme.*

private val PeerColors = listOf(
    Color(0xFF00DAF3), // Cyan
    Color(0xFFE9B3FF), // Purple
    Color(0xFFFFB38A), // Orange
    Color(0xFFB3FFB3), // Green
    Color(0xFFFFB3E6)  // Pink
)

private fun getPeerColor(name: String): Color {
    if (name == "Me") return ElectricBlue
    val hash = name.hashCode()
    return PeerColors[kotlin.math.abs(hash) % PeerColors.size]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    KineticTheme {
        Scaffold(
            containerColor = Obsidian,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Local Mesh Group",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(CyanNeon)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "${state.peerCount} PEERS ONLINE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = OnSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnSurface)
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = OnSurface)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Obsidian,
                        titleContentColor = OnSurface
                    )
                )
            },
            bottomBar = {
                ChatInputBar(
                    text = state.inputText,
                    onTextChange = { viewModel.sendIntent(ChatIntent.UpdateInput(it)) },
                    onSendClick = { viewModel.sendIntent(ChatIntent.SendMessage) },
                    onAttachClick = { viewModel.sendIntent(ChatIntent.PickFile) }
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    reverseLayout = true,
                    contentPadding = PaddingValues(bottom = 16.dp, top = 16.dp)
                ) {
                    items(state.messages.reversed()) { message ->
                        MessageItem(
                            message = message,
                            onFileClick = {
                                message.localPath?.let { path ->
                                    viewModel.sendIntent(ChatIntent.OpenFile(path))
                                }
                            },
                            onFileLongClick = {
                                message.localPath?.let { path ->
                                    viewModel.sendIntent(ChatIntent.SaveFile(path))
                                }
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                    
                    item {
                        SystemStatusMessage("P2P Encrypted Session Started")
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MessageItem(message: ChatMessage, onFileClick: () -> Unit, onFileLongClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        if (!message.isFromMe) {
            Text(
                text = message.sender,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = getPeerColor(message.sender),
                modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
            )
        }

        val bubbleShape = if (message.isFromMe) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
        } else {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
        }

        when (message.type) {
            MessageType.TEXT -> TextBubble(message, bubbleShape)
            MessageType.FILE -> {
                val isImage = message.fileName?.let { 
                    getPlatform().getMimeTypeFromFileName(it).startsWith("image/") 
                } ?: false
                
                if (isImage) {
                    ImageBubble(message, onFileClick, onFileLongClick, bubbleShape)
                } else {
                    FileBubble(message, onFileClick, onFileLongClick, bubbleShape)
                }
            }
            MessageType.SYSTEM -> {} 
        }
    }
}

@Composable
fun TextBubble(message: ChatMessage, bubbleShape: Shape) {
    Box(
        modifier = Modifier
            .widthIn(max = 300.dp)
            .clip(bubbleShape)
            .background(if (message.isFromMe) SurfaceContainerHighest else SurfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (message.isFromMe) OnSurface else OnSurface.copy(alpha = 0.9f)
        )
    }
}

@Composable
fun SystemStatusMessage(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(SurfaceContainerLow.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Lock, null, tint = OnSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    onAttachClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onAttachClick) {
            Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = OnSurfaceVariant)
        }
        
        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(CircleShape)
                .background(SurfaceContainerLow)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            TextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Message Local Mesh...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant.copy(alpha = 0.5f)
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = ElectricBlue
                ),
                singleLine = true
            )
        }

        Spacer(Modifier.width(12.dp))

        IconButton(
            onClick = onSendClick,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .primaryGradient()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send, 
                contentDescription = "Send", 
                tint = OnPrimaryContainer, 
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
