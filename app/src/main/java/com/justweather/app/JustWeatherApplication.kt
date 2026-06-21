package com.justweather.app

import android.app.Application

class JustWeatherApplication : Application() {
    val container: AppContainer by lazy { AppContainer(applicationContext) }
}
