package com.example

import android.app.Application
import com.example.data.backup.BackupManager
import com.example.data.local.MahabbatDatabase
import com.example.data.prefs.AppPreferences
import com.example.data.repository.QuranRepository

class AppContainer(application: Application) {
    val database: MahabbatDatabase = MahabbatDatabase.getInstance(application)
    val repository: QuranRepository = QuranRepository(application, database)
    val preferences: AppPreferences = AppPreferences(application)
    val backupManager: BackupManager = BackupManager(application, database)
}

class MahabbatAlQuranApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
