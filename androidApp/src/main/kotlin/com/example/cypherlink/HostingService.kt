package com.example.cypherlink

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

class HostingService : Service() {

    companion object {
        const val CHANNEL_ID = "hosting_service_channel"
        const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("HostingService", "Starting background host")
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("CypherLink Mesh Active")
            .setContentText("Your P2P node is running in the background.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        // Robust Server & Discovery Persistence
        try {
            val platform = getPlatform()

            // 1. Ensure the WebSocket server is running
            platform.chatServer?.start(8080)

            // 2. Ensure the discovery service is registered
            // We use a default name if none provided, or better, the Platform already knows its ID
            platform.networkDiscovery?.registerService("CypherLink Node", 8080)

            Log.d("HostingService", "Mesh Node & Discovery fully persistent in background")
        } catch (e: Exception) {
            Log.e("HostingService", "Failed to sustain mesh in background", e)
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d("HostingService", "Stopping background host service")
        // Note: We don't unregister here because the Platform singleton
        // might still be active and we want to control stop explicitly.
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Mesh Connectivity",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }
}
