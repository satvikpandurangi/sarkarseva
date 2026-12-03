package com.sarkarseva.app

import android.app.Application
import com.sarkarseva.app.di.AppContainer

class SarkarSevaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
