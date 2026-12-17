package com.grandocean.qianshu.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.grandocean.qianshu.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
