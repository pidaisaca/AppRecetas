package com.example.recetas

import android.app.Application
import com.example.recetas.data.di.AppContainer

class RecetasApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
