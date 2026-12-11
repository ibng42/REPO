package com.example.inputmapper

import android.app.Application
import com.example.inputmapper.data.database.AppDatabase
import com.example.inputmapper.data.preferences.SettingsDataStore
import com.example.inputmapper.data.repository.GameRepository
import com.example.inputmapper.data.repository.KeymapRepository

class InputMapperApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val settingsDataStore by lazy { SettingsDataStore(this) }
    val gameRepository by lazy { GameRepository(database.gameDao()) }
    val keymapRepository by lazy { KeymapRepository(database.keymapDao()) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: InputMapperApp
            private set
    }
}
