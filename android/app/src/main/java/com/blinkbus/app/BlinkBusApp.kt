package com.blinkbus.app

import android.app.Application
import com.blinkbus.app.data.mock.MockRepository
import com.blinkbus.app.data.repository.AppSessionHolder
import org.maplibre.android.MapLibre

class BlinkBusApp : Application() {
    lateinit var sessionHolder: AppSessionHolder
        private set

    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
        MockRepository.init(this)
        sessionHolder = AppSessionHolder(this)
    }
}
