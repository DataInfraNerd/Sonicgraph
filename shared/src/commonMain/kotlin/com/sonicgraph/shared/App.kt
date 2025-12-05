package com.sonicgraph.shared

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sonicgraph.features.composer.presentation.ComposerScreen
import com.sonicgraph.shared.theme.SonicGraphTheme
import org.koin.compose.KoinContext

@Composable
fun App() {
    KoinContext {
        SonicGraphTheme {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "composer") {
                composable("composer") {
                    ComposerScreen()
                }
            }
        }
    }
}
