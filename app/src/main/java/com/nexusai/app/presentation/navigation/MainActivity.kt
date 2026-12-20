package com.nexusai.app.presentation.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.nexusai.app.R
import com.nexusai.app.presentation.conversation.ConversationScreen
import com.nexusai.app.presentation.dashboard.DashboardScreen
import com.nexusai.app.presentation.engine.EngineScreen
import com.nexusai.app.presentation.memory.MemoryScreen
import com.nexusai.app.presentation.npccreator.NpcCreatorScreen
import com.nexusai.app.presentation.behavior.BehaviorScreen
import com.nexusai.app.presentation.project.ProjectScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NexusNavigation()
        }
    }
}

@Composable
fun NexusNavigation() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        NavHost(
            navController = navController,
            startRoute = "dashboard"
        ) {
            composable("dashboard") { DashboardScreen(navController) }
            composable("npcs") { NpcCreatorScreen(navController) }
            composable(
                "conversation",
                arguments = listOf(
                    navArgument("npcId") { type = NavType.StringType },
                    navArgument("npcName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val npcId = backStackEntry.arguments?.getString("npcId") ?: ""
                val npcName = backStackEntry.arguments?.getString("npcName") ?: ""
                ConversationScreen(navController, npcId, npcName)
            }
            composable(
                "memory",
                arguments = listOf(
                    navArgument("npcId") { type = NavType.StringType },
                    navArgument("npcName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val npcId = backStackEntry.arguments?.getString("npcId") ?: ""
                val npcName = backStackEntry.arguments?.getString("npcName") ?: ""
                MemoryScreen(navController, npcId, npcName)
            }
            composable("behavior") { BehaviorScreen(navController) }
            composable("engine") { EngineScreen(navController) }
            composable("project") { ProjectScreen(navController) }
        }
    }
}
