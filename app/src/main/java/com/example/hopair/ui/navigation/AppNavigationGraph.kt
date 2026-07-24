package com.example.hopair.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hopair.data.network.NearbyMeshManager
import com.example.hopair.ui.screens.ChatScreen
import com.example.hopair.ui.screens.DiscoveryScreen

@Composable
fun AppNavigationEntry(meshManager: NearbyMeshManager) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Discovery.route
    ) {
        composable(route = Screen.Discovery.route) {
            DiscoveryScreen(meshManager = meshManager, onNodeClick = { id, name ->
                meshManager.connectToNode(id)
                navController.navigate(Screen.Chat.createRoute(id, name))
            })
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("peerId") { type = NavType.StringType },
                navArgument("peerName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("peerId") ?: "unknown_id"
            val name = backStackEntry.arguments?.getString("peerName") ?: "Unknown Device"

            // Pass the meshManager directly here to bind UI states to the radio layer
            ChatScreen(meshManager = meshManager, peerId = id, peerName = name)
        }
    }
}