package com.sonicgraph

import androidx.compose.ui.window.ComposeUIViewController
import com.sonicgraph.shared.App
import com.sonicgraph.di.appModule
import org.koin.core.context.startKoin

fun MainViewController() = ComposeUIViewController {
    App()
}

fun initKoin() {
    startKoin {
        modules(appModule)
    }
}
