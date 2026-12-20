package com.nexusai.app.presentation.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

val ConversationArgs = listOf(
    navArgument("npcId") { type = NavType.StringType },
    navArgument("npcName") { type = NavType.StringType }
)

val MemoryArgs = listOf(
    navArgument("npcId") { type = NavType.StringType },
    navArgument("npcName") { type = NavType.StringType }
)
