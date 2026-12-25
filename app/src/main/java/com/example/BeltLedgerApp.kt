package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.audio.FightAudioEngine
import com.example.data.local.BeltLedgerDatabase
import com.example.data.preferences.UserPrefsDataStore
import com.example.data.remote.EspnMmaApi
import com.example.data.remote.WikimediaPhotoApi
import com.example.data.repository.BeltLedgerRepository
import com.example.sync.AutoSyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class BeltLedgerApp : Application(), ImageLoaderFactory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database: BeltLedgerDatabase by lazy { BeltLedgerDatabase.getInstance(this) }
    val prefs: UserPrefsDataStore by lazy { UserPrefsDataStore(this) }
    val api: EspnMmaApi by lazy { EspnMmaApi.create() }
    val photoApi: WikimediaPhotoApi by lazy { WikimediaPhotoApi.create() }
    val audioEngine: FightAudioEngine by lazy { FightAudioEngine(this) }
    val repository: BeltLedgerRepository by lazy {
        BeltLedgerRepository(
            context = this,
            dao = database.dao(),
            prefs = prefs,
            api = api,
            photoApi = photoApi,
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            val enabled = runCatching { prefs.preferences.first().autoSyncEnabled }.getOrDefault(true)
            if (enabled) {
                AutoSyncScheduler.scheduleEvery12Hours(this@BeltLedgerApp)
            } else {
                AutoSyncScheduler.cancel(this@BeltLedgerApp)
            }
        }
    }

    /**
     * Configures Coil globally with a descriptive User-Agent header so Wikimedia Commons
     * serves high-resolution fighter, executive, and venue photographs reliably with caching.
     */
    override fun newImageLoader(): ImageLoader {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", WikimediaPhotoApi.USER_AGENT)
                    .build()
                chain.proceed(req)
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .crossfade(true)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("ufc_photo_cache"))
                    .maxSizeBytes(64L * 1024L * 1024L)
                    .build()
            }
            .build()
    }
}
