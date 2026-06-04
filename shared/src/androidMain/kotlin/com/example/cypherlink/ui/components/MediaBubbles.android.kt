package com.example.cypherlink.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.cypherlink.features.chat.ChatMessage
import java.io.File

@OptIn(ExperimentalFoundationApi::class)
@Composable
actual fun ImageBubble(
    message: ChatMessage,
    onImageClick: () -> Unit,
    onImageLongClick: () -> Unit,
    bubbleShape: Shape
) {
    val bitmap = remember(message.localPath) {
        message.localPath?.let { path ->
            try {
                BitmapFactory.decodeFile(path)
            } catch (e: Exception) {
                null
            }
        }
    }

    Box(
        modifier = Modifier
            .widthIn(max = 260.dp)
            .heightIn(max = 300.dp)
            .clip(bubbleShape)
            .combinedClickable(
                onClick = onImageClick,
                onLongClick = onImageLongClick
            )
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = message.fileName,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Fallback to FileBubble if image fails to load
            FileBubble(message, onImageClick, onImageLongClick, bubbleShape)
        }
    }
}
