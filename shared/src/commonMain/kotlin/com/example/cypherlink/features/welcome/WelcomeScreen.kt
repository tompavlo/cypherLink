package com.example.cypherlink.features.welcome

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cypherlink.ui.theme.*

@Composable
fun WelcomeScreen(
    onHostClick: () -> Unit,
    onFindClick: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lan,
                    contentDescription = null,
                    tint = ElectricBlue,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "CipherLink",
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnSurface
                )
            }

            Spacer(Modifier.weight(1f))

            // Radar Visual
            Box(
                modifier = Modifier.size(300.dp),
                contentAlignment = Alignment.Center
            ) {
                RadarVisual()
                
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = PillShape,
                    color = Obsidian,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Action Buttons
            WelcomeActionButton(
                title = "Host a Chatroom",
                subtitle = "Create a local secure node",
                icon = Icons.Default.Router,
                isPrimary = true,
                onClick = onHostClick
            )
            
            Spacer(Modifier.height(16.dp))

            WelcomeActionButton(
                title = "Find a Chatroom",
                subtitle = "Scan local network peers",
                icon = Icons.Default.Search,
                isPrimary = false,
                onClick = onFindClick
            )

            Spacer(Modifier.height(80.dp)) // Increased from 40.dp to push buttons up

            // Footer
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "NO INTERNET REQUIRED - LOCAL NETWORK ONLY",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
            
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun RadarVisual() {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = center
        val maxRadius = size.minDimension / 2
        
        // Concentric circles
        for (i in 1..4) {
            drawCircle(
                color = ElectricBlue.copy(alpha = 0.1f * i),
                radius = maxRadius * (i / 4f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        
        // Radar scan effect (Animated rotation)
        rotate(rotation) {
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to Color.Transparent,
                    0.5f to ElectricBlue.copy(alpha = 0.4f),
                    1.0f to Color.Transparent,
                    center = center
                ),
                startAngle = 0f,
                sweepAngle = 90f,
                useCenter = true
            )
        }
    }
}

@Composable
fun WelcomeActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    // Arrow animation logic
    val arrowOffset by animateDpAsState(
        targetValue = if (isPressed) 12.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    val content = @Composable {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(20.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = PillShape,
                color = if (isPrimary) Color.White.copy(alpha = 0.2f) else Obsidian.copy(alpha = 0.5f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            Spacer(Modifier.weight(1f))
            
            if (isPrimary) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.offset(x = arrowOffset)
                )
            }
        }
    }

    if (isPrimary) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(MaterialTheme.shapes.large)
                .primaryGradient()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
        ) {
            content()
        }
    } else {
        GlassBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            cornerRadius = 16.dp
        ) {
            content()
        }
    }
}
