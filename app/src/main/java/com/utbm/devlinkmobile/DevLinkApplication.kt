package com.utbm.devlinkmobile

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.utbm.devlinkmobile.data.DevLinkDatabase
import com.utbm.devlinkmobile.data.DevLinkRepository
import com.utbm.devlinkmobile.data.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DevLinkApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: DevLinkRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val database = DevLinkDatabase.getDatabase(this)

        repository = DevLinkRepository(
            context = this,
            database = database,
            sessionStore = SessionStore(this),
        )

        applicationScope.launch {
            try {
                repository.seedDemoDataIfNeeded()
            } catch (e: Exception) {
                Log.e("DevLink", "Failed to seed demo data", e)
            }
        }
    }
}
