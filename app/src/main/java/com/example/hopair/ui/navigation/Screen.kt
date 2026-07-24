package com.example.hopair.ui.navigation

sealed class Screen(val route: String) {
    data object Discovery : Screen("discovery_screen")
    data object Chat : Screen("chat_screen/{peerId}/{peerName}") {
        fun createRoute(peerId: String, peerName: String): String {
            return "chat_screen/$peerId/$peerName"
        }
    }
}