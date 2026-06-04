package com.example.cypherlink.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cypherlink.features.chat.ChatMessage
import com.example.cypherlink.ui.theme.NeonPurple
import com.example.cypherlink.ui.theme.OnSurface
import com.example.cypherlink.ui.theme.OnSurfaceVariant
import com.example.cypherlink.ui.theme.GlassBox

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileBubble(
    message: ChatMessage,
    onFileClick: () -> Unit,
    onFileLongClick: () -> Unit,
    bubbleShape: Shape
) {
    GlassBox(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .clip(bubbleShape)
            .combinedClickable(
                onClick = onFileClick,
                onLongClick = onFileLongClick
            ),
        shape = bubbleShape,
        blurRadius = 12.dp,
        opacity = 0.1f
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(8.dp),
                color = NeonPurple.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Description, null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                }
            }
            
            Spacer(Modifier.width(12.dp))
            
            Column {
                Text(
                    message.fileName ?: "unknown_file",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = OnSurface
                )
                Text(
                    "${message.fileSize ?: "0 KB"} • Tap to view",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
expect fun ImageBubble(
    message: ChatMessage,
    onImageClick: () -> Unit,
    onImageLongClick: () -> Unit,
    bubbleShape: Shape
)
