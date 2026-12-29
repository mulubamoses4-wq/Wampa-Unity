package com.example

import android.app.Application
import com.example.data.WampaRepository
import com.example.data.local.WampaDatabase

class WampaApplication : Application() {
    lateinit var repository: WampaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = WampaDatabase.getInstance(this)
        repository = WampaRepository(this, database)
    }
}
