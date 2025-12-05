package com.sonicgraph

import android.app.Application
import com.sonicgraph.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SonicGraphApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@SonicGraphApp)
            modules(appModule)
        }
    }
}
