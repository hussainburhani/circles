package com.hussain.circles

import android.app.Application
import com.hussain.circles.data.AppDatabase

class CirclesApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
