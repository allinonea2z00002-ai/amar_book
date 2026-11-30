package com.amarboi.app

import android.app.Application
import com.amarboi.app.data.AmarBoiRepository

class AmarBoiApp : Application() {
    val repository: AmarBoiRepository by lazy { AmarBoiRepository(this) }
}
