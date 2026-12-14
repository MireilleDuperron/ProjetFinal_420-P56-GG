package gg.techinfo.p56

import android.app.Application
import gg.techinfo.p56.data.AppContainer
import gg.techinfo.p56.data.DefaultAppContainer

class FilmsApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}