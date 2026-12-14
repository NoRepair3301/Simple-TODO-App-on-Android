package com.apep.todone

import android.app.Application

/** Application class; owns the [AppContainer]. */
class ToDoneApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
