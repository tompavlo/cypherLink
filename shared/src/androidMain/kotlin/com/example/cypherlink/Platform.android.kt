package com.example.cypherlink

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Base64
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.cypherlink.network.ChatServer
import com.example.cypherlink.network.NetworkDiscovery
import com.example.cypherlink.network.AndroidNetworkDiscovery
import com.example.cypherlink.network.AndroidChatServer
import io.github.aakira.napier.Napier
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.websocket.*
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface

class AndroidPlatform(context: Context) : Platform {
    private val appContext = context.applicationContext
    
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
    override val networkDiscovery: NetworkDiscovery = AndroidNetworkDiscovery(appContext)
    override val chatServer: ChatServer = AndroidChatServer()
    
    override val httpClient: HttpClient = HttpClient {
        install(WebSockets) {
            maxFrameSize = 100 * 1024 * 1024 
            pingIntervalMillis = 20000 
        }
        install(HttpTimeout) {
            connectTimeoutMillis = 30000
            requestTimeoutMillis = 60000
            socketTimeoutMillis = 60000
        }
    }

    override fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is Inet4Address) {
                        return address.hostAddress ?: "Unknown"
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return "127.0.0.1"
    }

    override fun startBackgroundHosting() {
        val intent = Intent(appContext, Class.forName("com.example.cypherlink.HostingService"))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appContext.startForegroundService(intent)
        } else {
            appContext.startService(intent)
        }
    }

    override fun stopBackgroundHosting() {
        val intent = Intent(appContext, Class.forName("com.example.cypherlink.HostingService"))
        appContext.stopService(intent)
        chatServer.stop()
    }

    private var filePickerCallback: ((String, String, String) -> Unit)? = null

    override fun pickFile(onFilePicked: (name: String, size: String, data: String) -> Unit) {
        filePickerCallback = onFilePicked
        filePickerLauncher?.invoke()
    }

    override fun getMimeTypeFromFileName(fileName: String): String {
        val extension = fileName.substringAfterLast(".", "").lowercase()
        return when(extension) {
            "mov" -> "video/quicktime"
            "mp4" -> "video/mp4"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "pdf" -> "application/pdf"
            "txt" -> "text/plain"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "*/*"
        }
    }

    override fun saveToCache(name: String, data: String): String {
        try {
            val bytes = Base64.decode(data, Base64.DEFAULT)
            // Use internal cache directory specifically mapped in file_paths.xml
            val cacheDir = File(appContext.cacheDir, "mesh_cache")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, name)
            file.writeBytes(bytes)
            Napier.d("FilePicker: Saved to cache path: ${file.absolutePath}")
            return file.absolutePath
        } catch (e: Exception) {
            Napier.e("FilePicker: Error saving to cache", e)
            return ""
        }
    }

    override fun openFile(path: String) {
        try {
            val file = File(path)
            if (!file.exists()) {
                Napier.e("FilePicker: Cannot open, file does not exist at $path")
                return
            }

            val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.provider", file)
            val mimeType = getMimeTypeFromFileName(file.name)
            
            Napier.d("FilePicker: Opening file URI: $uri with type: $mimeType")

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                // Critical for modern Android cross-app sharing
                clipData = ClipData.newRawUri(null, uri)
            }
            appContext.startActivity(intent)
        } catch (e: Exception) {
            Napier.e("FilePicker: Error opening file", e)
            showToast("Error: Could not open viewer")
        }
    }

    override fun saveToPublicGallery(path: String) {
        try {
            val file = File(path)
            if (!file.exists()) return
            val bytes = file.readBytes()
            val mimeType = getMimeTypeFromFileName(file.name)
            
            val collectionUri = when {
                mimeType.startsWith("video/") -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                else -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val relativePath = if (mimeType.startsWith("video/")) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "$relativePath/CypherLink")
                }
            }

            val resolver = appContext.contentResolver
            val uri = resolver.insert(collectionUri, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { it.write(bytes) }
                showToast("Saved to Device: ${file.name}")
            }
        } catch (e: Exception) {
            Napier.e("FilePicker: Error saving to gallery", e)
        }
    }

    private fun showToast(message: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    // Legacy interface support
    override fun saveAndOpenFile(name: String, data: String) {
        val path = saveToCache(name, data)
        if (path.isNotEmpty()) openFile(path)
    }

    override fun saveFileToPublic(name: String, data: String) {
        val path = saveToCache(name, data)
        if (path.isNotEmpty()) saveToPublicGallery(path)
    }

    override fun showNotification(title: String, message: String) {
        val channelId = "chat_notifications"
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(channelId, "Chat Messages", android.app.NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        val intent = appContext.packageManager.getLaunchIntentForPackage(appContext.packageName)
        val pendingIntent = android.app.PendingIntent.getActivity(
            appContext, 0, intent, 
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = androidx.core.app.NotificationCompat.Builder(appContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(101, notification)
    }

    fun handleFileResult(uri: Uri) {
        try {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    val name = cursor.getString(nameIndex) ?: "unknown_file"
                    val size = cursor.getLong(sizeIndex)
                    val inputStream = appContext.contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes() ?: return@use
                    inputStream.close()
                    val base64Data = Base64.encodeToString(bytes, Base64.DEFAULT)
                    filePickerCallback?.invoke(name, "${size / 1024} KB", base64Data)
                }
            }
        } catch (e: Exception) {
            Napier.e("FilePicker: Error processing result", e)
        }
    }
}

var filePickerLauncher: (() -> Unit)? = null
actual fun platformTimeMillis(): Long = System.currentTimeMillis()
private var platformInstance: AndroidPlatform? = null
fun initAndroidPlatform(context: Context) {
    if (platformInstance == null) platformInstance = AndroidPlatform(context)
}
actual fun getPlatform(): Platform = platformInstance ?: throw Exception("Platform not initialized!")
