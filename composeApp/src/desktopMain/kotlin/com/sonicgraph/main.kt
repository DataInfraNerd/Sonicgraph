package com.sonicgraph

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.sonicgraph.shared.App
import com.sonicgraph.di.appModule
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

fun main() {
    // Initialize Koin for Desktop before the application starts
    try {
        startKoin {
            modules(appModule)
        }
        println("Koin initialized successfully.")
    } catch (e: Exception) {
        e.printStackTrace()
    }

    application {
        Window(onCloseRequest = ::exitApplication, title = "SonicGraph") {
            println("Window is being composed.")
            App()
        }
    }
}
