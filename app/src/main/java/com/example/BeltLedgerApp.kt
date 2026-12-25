package com.example

import android.app.Application
import com.example.data.local.BeltLedgerDatabase
import com.example.data.preferences.UserPrefsDataStore
import com.example.data.remote.EspnMmaApi
import com.example.data.repository.BeltLedgerRepository

class BeltLedgerApp : Application() {
    val database: BeltLedgerDatabase by lazy { BeltLedgerDatabase.getInstance(this) }
    val prefs: UserPrefsDataStore by lazy { UserPrefsDataStore(this) }
    val api: EspnMmaApi by lazy { EspnMmaApi.create() }
    val repository: BeltLedgerRepository by lazy {
        BeltLedgerRepository(
            context = this,
            dao = database.dao(),
            prefs = prefs,
            api = api,
        )
    }
}
