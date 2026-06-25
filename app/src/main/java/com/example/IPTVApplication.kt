package com.example

import android.app.Application
import com.example.core.di.AppContainer

class IPTVApplication : Application() {
    
    // Thread-safe manual dependency container
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
