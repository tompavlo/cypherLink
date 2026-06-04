package com.example.cypherlink

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.cypherlink.features.chat.ChatScreen
import com.example.cypherlink.features.chat.ChatViewModel
import com.example.cypherlink.features.chat.ChatIntent
import com.example.cypherlink.network.ChatClient
import com.example.cypherlink.features.discovery.DiscoveryEffect
import com.example.cypherlink.features.discovery.DiscoveryScreen
import com.example.cypherlink.features.discovery.DiscoveryViewModel
import com.example.cypherlink.features.host.HostDashboardScreen
import com.example.cypherlink.features.host.HostEffect
import com.example.cypherlink.features.host.HostIntent
import com.example.cypherlink.features.host.HostViewModel
import com.example.cypherlink.features.welcome.WelcomeScreen
import com.example.cypherlink.navigation.Screen
import com.example.cypherlink.ui.theme.KineticTheme
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.example.cypherlink.ui.CommonBackHandler

@Composable
@Preview
fun App() {
    val platform = remember { getPlatform() }
    val networkDiscovery = platform.networkDiscovery
    val chatClient = remember { ChatClient(platform.httpClient) }
    
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }

    // Persistent Chat ViewModel for background notifications
    val chatViewModel = remember { ChatViewModel(chatClient) }

    // Persistent Host ViewModel for background hosting
    val hostViewModel = remember(networkDiscovery) {
        if (networkDiscovery != null) {
            HostViewModel(
                networkDiscovery = networkDiscovery,
                chatServer = platform.chatServer,
                localIpAddress = platform.getLocalIpAddress()
            )
        } else null
    }

    // Effect handling for persistent host session
    LaunchedEffect(hostViewModel) {
        hostViewModel?.effect?.onEach { effect ->
            when (effect) {
                HostEffect.NavigateToWelcome -> {
                    currentScreen = Screen.Welcome
                }
                HostEffect.StartBackgroundService -> {
                    platform.startBackgroundHosting()
                }
                HostEffect.StopBackgroundService -> {
                    platform.stopBackgroundHosting()
                }
                else -> {}
            }
        }?.launchIn(this)
    }

    // Navigation Stack for back handling
    val navigationStack = remember { mutableStateListOf<Screen>(Screen.Welcome) }

    fun navigateTo(screen: Screen) {
        navigationStack.add(screen)
        currentScreen = screen
    }

    fun navigateBack() {
        if (navigationStack.size > 1) {
            navigationStack.removeAt(navigationStack.size - 1)
            currentScreen = navigationStack.last()
        }
    }

    KineticTheme {
        CommonBackHandler(enabled = navigationStack.size > 1) {
            navigateBack()
        }

        when (val screen = currentScreen) {
            Screen.Welcome -> {
                WelcomeScreen(
                    onHostClick = { navigateTo(Screen.HostDashboard) },
                    onFindClick = { navigateTo(Screen.Discovery) }
                )
            }
            Screen.Discovery -> {
                if (networkDiscovery != null) {
                    val discoveryViewModel = remember { DiscoveryViewModel(networkDiscovery) }
                    
                    LaunchedEffect(discoveryViewModel) {
                        discoveryViewModel.effect.onEach { effect ->
                            when (effect) {
                                is DiscoveryEffect.NavigateToChat -> {
                                    navigateTo(Screen.Chat(effect.host, effect.port, effect.isHost))
                                }
                                else -> {}
                            }
                        }.launchIn(this)
                    }

                    DiscoveryScreen(
                        discoveryViewModel,
                        onBackClick = { navigateBack() }
                    )
                } else {
                    Text("Network Discovery not supported on this platform.")
                }
            }
            Screen.HostDashboard -> {
                if (hostViewModel != null) {
                    LaunchedEffect(Unit) {
                        hostViewModel.sendIntent(HostIntent.StartHosting)
                    }

                    HostDashboardScreen(
                        viewModel = hostViewModel,
                        onDiscoveryClick = { navigateTo(Screen.Discovery) },
                        onChatsClick = { navigateTo(Screen.Chat("localhost", 8080, true)) }
                    )
                } else {
                    Text("Hosting not supported on this platform.")
                }
            }
            is Screen.Chat -> {
                DisposableEffect(Unit) {
                    chatViewModel.setScreenActive(true)
                    chatViewModel.sendIntent(ChatIntent.Connect(screen.host, screen.port))
                    onDispose { 
                        chatViewModel.setScreenActive(false)
                    }
                }

                ChatScreen(
                    viewModel = chatViewModel,
                    onBackClick = { navigateBack() }
                )
            }
        }
    }
}
