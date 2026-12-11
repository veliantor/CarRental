package com.example.carrental

import android.app.Application
import com.example.carrental.data.AppContainer
import com.example.carrental.data.seedDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CarRentalApp : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        container = AppContainer(this)

        applicationScope.launch {
            container.seedDatabase()
        }
    }
}
