package com.example.cypherlink.navigation

sealed class Screen {
    object Welcome : Screen()
    object Discovery : Screen()
    object HostDashboard : Screen()
    data class Chat(val host: String, val port: Int, val isHost: Boolean) : Screen()
}
