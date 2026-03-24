package com.matte.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.matte.MatteApp
import com.matte.ui.navigation.MatteNavGraph
import com.matte.ui.navigation.Routes
import com.matte.ui.theme.MatteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MatteApp

        setContent {
            MatteTheme {
                val setupCompleted by app.settingsRepository.setupCompleted.collectAsState(initial = false)
                val navController = rememberNavController()

                MatteNavGraph(
                    navController = navController,
                    app = app,
                    startDestination = if (setupCompleted) Routes.HOME else Routes.SETUP,
                )
            }
        }
    }
}
