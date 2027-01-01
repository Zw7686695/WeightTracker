package com.example.weighttracker

import android.app.Application
import com.example.weighttracker.data.AppDatabase
import com.example.weighttracker.data.SettingsStore
import com.example.weighttracker.data.WeightRepository

class App : Application() {

    lateinit var repository: WeightRepository
        private set
    lateinit var settingsStore: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.get(this)
        repository = WeightRepository(db.entryDao())
        settingsStore = SettingsStore(this)
    }
}
