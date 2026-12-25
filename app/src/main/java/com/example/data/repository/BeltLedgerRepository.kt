package com.example.data.repository

import android.content.Context
import com.example.data.local.BeltLedgerDao
import com.example.data.local.EventEntity
import com.example.data.local.FightHistoryEntity
import com.example.data.local.FighterEntity
import com.example.data.local.NewsArticleEntity
import com.example.data.local.SeedChampionsAndRoster
import com.example.data.local.SeedHistoryAndEvents
import com.example.data.local.SeedNewsAndInterviews
import com.example.data.local.SeedVideos
import com.example.data.local.VideoEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPrefsDataStore
import com.example.data.remote.EspnMmaApi
import com.example.notifications.FightAlertScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

sealed interface SyncResult {
    data class Success(val newArticles: Int, val newEvents: Int) : SyncResult
    data class OfflineFallback(val message: String) : SyncResult
}

class BeltLedgerRepository(
    private val context: Context,
    private val dao: BeltLedgerDao,
    private val prefs: UserPrefsDataStore,
    private val api: EspnMmaApi,
) {
    val champions: Flow<List<FighterEntity>> = dao.observeChampions()
    val activeRoster: Flow<List<FighterEntity>> = dao.observeActiveRoster()
    val allFighters: Flow<List<FighterEntity>> = dao.observeAllFighters()
    val allFights: Flow<List<FightHistoryEntity>> = dao.observeAllFights()
    val upcomingEvents: Flow<List<EventEntity>> = dao.observeUpcomingEvents()
    val archiveEvents: Flow<List<EventEntity>> = dao.observeArchiveEvents()
    val newsArticles: Flow<List<NewsArticleEntity>> = dao.observeAllNews()
    val videos: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val userPreferences: Flow<UserPreferences> = prefs.preferences

    fun observeFighter(id: String): Flow<FighterEntity?> = dao.observeFighterById(id)
    fun observeFightsForFighter(id: String): Flow<List<FightHistoryEntity>> = dao.observeFightsForFighter(id)
    fun observeEvent(id: String): Flow<EventEntity?> = dao.observeEventById(id)
    fun observeArticle(id: String): Flow<NewsArticleEntity?> = dao.observeArticleById(id)
    fun observeVideo(id: String): Flow<VideoEntity?> = dao.observeVideoById(id)
    fun observeVideosForFighter(id: String): Flow<List<VideoEntity>> = dao.observeVideosForFighter(id)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getFighterCount() == 0) {
            dao.insertFighters(SeedChampionsAndRoster.fighters)
        }
        if (dao.getFightCount() == 0) {
            dao.insertFights(SeedHistoryAndEvents.fights)
        }
        if (dao.getEventCount() == 0) {
            dao.insertEvents(SeedHistoryAndEvents.events)
        }
        if (dao.getNewsCount() == 0) {
            dao.insertNews(SeedNewsAndInterviews.articles)
        }
        if (dao.getVideoCount() == 0) {
            dao.insertVideos(SeedVideos.videos)
        }
    }

    suspend fun toggleFighterFavorite(fighter: FighterEntity) = withContext(Dispatchers.IO) {
        dao.setFighterFavorite(fighter.id, !fighter.isFavorite)
    }

    suspend fun toggleArticleBookmark(article: NewsArticleEntity) = withContext(Dispatchers.IO) {
        dao.setArticleBookmarked(article.id, !article.isBookmarked)
    }

    suspend fun toggleVideoBookmark(video: VideoEntity) = withContext(Dispatchers.IO) {
        dao.setVideoBookmarked(video.id, !video.isBookmarked)
    }

    suspend fun setEventReminder(event: EventEntity, enabled: Boolean, leadMinutes: Int = event.reminderLeadMinutes) =
        withContext(Dispatchers.IO) {
            dao.updateEventReminder(event.id, enabled, leadMinutes)
            if (enabled) {
                FightAlertScheduler.scheduleAlert(context, event, leadMinutes)
            } else {
                FightAlertScheduler.cancelAlert(context, event.id)
            }
        }

    fun sendTestAlert(event: EventEntity) {
        FightAlertScheduler.sendInstantPreview(context, event)
    }

    suspend fun setTimeZone(zone: String) = prefs.setTimeZone(zone)
    suspend fun setDarkTheme(dark: Boolean) = prefs.setDarkTheme(dark)

    suspend fun refreshLiveFeed(): SyncResult = withContext(Dispatchers.IO) {
        try {
            val newsResp = api.getLatestNews()
            val mappedArticles = newsResp.articles.mapIndexedNotNull { idx, dto ->
                val headline = dto.headline?.trim().orEmpty()
                if (headline.isEmpty()) return@mapIndexedNotNull null
                val desc = dto.description?.trim().orEmpty().ifEmpty { headline }
                val id = "live-${dto.id ?: headline.hashCode()}"
                val lower = headline.lowercase()
                val category = when {
                    lower.contains("interview") || lower.contains("says") || lower.contains("q&a") -> "Interview"
                    lower.contains("press") || lower.contains("conference") -> "Presser"
                    lower.contains("breakdown") || lower.contains("preview") || lower.contains("ranking") -> "Analysis"
                    else -> "Breaking"
                }
                NewsArticleEntity(
                    id = id,
                    title = headline,
                    category = category,
                    author = dto.byline?.trim().takeUnless { it.isNullOrEmpty() } ?: "Live MMA Wire",
                    source = "ESPN MMA Live",
                    publishedLabel = dto.published?.take(10) ?: "Live Update",
                    sortTimestamp = System.currentTimeMillis() - (idx * 60_000L),
                    readTimeMinutes = 3,
                    summary = desc,
                    body = "$desc\n\nLive headline pulled from the public MMA wire. Tap the source link below for full coverage and video clips.",
                    imageUrl = dto.images?.firstOrNull()?.url.orEmpty(),
                    sourceUrl = dto.links?.web?.href.orEmpty(),
                )
            }
            if (mappedArticles.isNotEmpty()) {
                dao.insertNewsIgnoreExisting(mappedArticles)
            }

            prefs.setLastSync(System.currentTimeMillis())
            SyncResult.Success(newArticles = mappedArticles.size, newEvents = 0)
        } catch (e: Exception) {
            SyncResult.OfflineFallback("Showing saved UFC ledger (live feed unavailable offline).")
        }
    }
}
