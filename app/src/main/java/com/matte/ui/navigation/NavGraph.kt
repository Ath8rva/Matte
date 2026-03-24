package com.matte.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.matte.MatteApp
import com.matte.ui.screens.CommandGuideScreen
import com.matte.ui.screens.CustomCommandsScreen
import com.matte.ui.screens.HistoryScreen
import com.matte.ui.screens.HomeScreen
import com.matte.ui.screens.SettingsScreen
import com.matte.ui.screens.SetupScreen

object Routes {
    const val SETUP = "setup"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val COMMAND_GUIDE = "command_guide"
    const val CUSTOM_COMMANDS = "custom_commands"
    const val HISTORY = "history"
}

@Composable
fun MatteNavGraph(
    navController: NavHostController,
    app: MatteApp,
    startDestination: String,
) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.SETUP) {
            SetupScreen(
                settingsRepository = app.settingsRepository,
                ollamaClient = app.ollamaClient,
                onSetupComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SETUP) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
                onNavigateToGuide = { navController.navigate(Routes.COMMAND_GUIDE) },
                onNavigateToCustomCommands = { navController.navigate(Routes.CUSTOM_COMMANDS) },
                onNavigateToHistory = { navController.navigate(Routes.HISTORY) },
                settingsRepository = app.settingsRepository,
                historyDao = app.database.commandHistoryDao(),
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                settingsRepository = app.settingsRepository,
                ollamaClient = app.ollamaClient,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.COMMAND_GUIDE) {
            CommandGuideScreen(
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.CUSTOM_COMMANDS) {
            CustomCommandsScreen(
                dao = app.database.customCommandDao(),
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                dao = app.database.commandHistoryDao(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
