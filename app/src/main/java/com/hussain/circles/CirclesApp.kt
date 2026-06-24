package com.hussain.circles

import android.app.Application
import com.google.android.libraries.places.api.Places
import com.hussain.circles.data.AppDatabase

class CirclesApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()
        if (!Places.isInitialized()) {
            try {
                Places.initialize(applicationContext, BuildConfig.MAPS_API_KEY)
            } catch (e: Exception) {
                // Places unavailable — map features won't work without a valid API key
            }
        }
    }
}
