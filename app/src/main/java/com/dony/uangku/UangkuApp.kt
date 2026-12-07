package com.dony.uangku

import android.app.Application
import com.dony.uangku.data.local.AppDatabase
import com.dony.uangku.data.repository.SettingsDataStore
import com.dony.uangku.data.repository.UangkuRepository
import com.dony.uangku.util.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class UangkuApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: UangkuRepository
        private set
    lateinit var settingsDataStore: SettingsDataStore
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.getInstance(this)
        settingsDataStore = SettingsDataStore(this)
        repository = UangkuRepository(db.uangkuDao(), settingsDataStore)

        appScope.launch {
            repository.seedInitialData()
            val s = settingsDataStore.settingsFlow.first()
            ReminderWorker.scheduleDailyReminder(this@UangkuApp, s.reminderEnabled, s.reminderHour, s.reminderMinute)
        }
    }
}
