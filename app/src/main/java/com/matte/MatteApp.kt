package com.matte

import android.app.Application
import com.matte.ai.OllamaClient
import com.matte.data.MatteDatabase
import com.matte.data.SettingsRepository

class MatteApp : Application() {

    lateinit var database: MatteDatabase
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var ollamaClient: OllamaClient
        private set

    override fun onCreate() {
        super.onCreate()
        database = MatteDatabase.getInstance(this)
        settingsRepository = SettingsRepository(this)
        ollamaClient = OllamaClient()
    }
}
