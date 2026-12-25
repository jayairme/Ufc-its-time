package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.EventEntity
import com.example.data.local.FightHistoryEntity
import com.example.data.local.FighterEntity
import com.example.data.local.NewsArticleEntity
import com.example.data.local.VideoEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.BeltLedgerRepository
import com.example.data.repository.SyncResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ChampFilter(val label: String) {
    ALL("All"),
    MEN("Men"),
    WOMEN("Women"),
    SPECIAL("BMF"),
}

enum class RosterSort(val label: String) {
    RANK("Rank"),
    WINS("Most Wins"),
    NAME("A–Z"),
    FINISHES("Finish %"),
}

data class MainUiState(
    val isLoading: Boolean = true,
    val champions: List<FighterEntity> = emptyList(),
    val activeRoster: List<FighterEntity> = emptyList(),
    val allFighters: List<FighterEntity> = emptyList(),
    val fights: List<FightHistoryEntity> = emptyList(),
    val upcomingEvents: List<EventEntity> = emptyList(),
    val archiveEvents: List<EventEntity> = emptyList(),
    val news: List<NewsArticleEntity> = emptyList(),
    val videos: List<VideoEntity> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class BeltLedgerViewModel(
    private val repository: BeltLedgerRepository,
) : ViewModel() {

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _seeded = MutableStateFlow(false)

    // Filter state holders
    val champFilter = MutableStateFlow(ChampFilter.ALL)
    val rosterQuery = MutableStateFlow("")
    val rosterDivision = MutableStateFlow("All")
    val rosterSort = MutableStateFlow(RosterSort.RANK)
    val rosterFavoritesOnly = MutableStateFlow(false)

    val historyTab = MutableStateFlow(0) // 0 = Bouts, 1 = Events
    val historyQuery = MutableStateFlow("")
    val historyEra = MutableStateFlow("All Eras")
    val historyResultFilter = MutableStateFlow("All")
    val historyTitleOnly = MutableStateFlow(false)

    val newsCategory = MutableStateFlow("All")
    val newsBookmarksOnly = MutableStateFlow(false)

    val mediaTab = MutableStateFlow(0) // 0 = Videos, 1 = News
    val videoCategory = MutableStateFlow("All")
    val videoQuery = MutableStateFlow("")
    val videoBookmarksOnly = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _seeded.value = true
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.champions,
        repository.activeRoster,
        repository.allFighters,
        repository.allFights,
        repository.upcomingEvents,
    ) { champs, roster, allFighters, fights, upcoming ->
        MainUiState(
            isLoading = champs.isEmpty() && !_seeded.value,
            champions = champs,
            activeRoster = roster,
            allFighters = allFighters,
            fights = fights,
            upcomingEvents = upcoming,
        )
    }.combine(
        combine(
            repository.archiveEvents,
            repository.newsArticles,
            repository.videos,
            repository.userPreferences,
            combine(_isSyncing, _statusMessage) { s, m -> s to m },
        ) { archive, news, videos, prefs, syncAndMsg ->
            SecondaryBundle(archive, news, videos, prefs, syncAndMsg.first, syncAndMsg.second)
        }
    ) { primary, secondary ->
        primary.copy(
            archiveEvents = secondary.archiveEvents,
            news = secondary.news,
            videos = secondary.videos,
            prefs = secondary.prefs,
            isSyncing = secondary.isSyncing,
            statusMessage = secondary.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private data class SecondaryBundle(
        val archiveEvents: List<EventEntity>,
        val news: List<NewsArticleEntity>,
        val videos: List<VideoEntity>,
        val prefs: UserPreferences,
        val isSyncing: Boolean,
        val statusMessage: String?,
    )

    fun observeFighter(id: String): Flow<FighterEntity?> = repository.observeFighter(id)
    fun observeFightsForFighter(id: String): Flow<List<FightHistoryEntity>> = repository.observeFightsForFighter(id)
    fun observeEvent(id: String): Flow<EventEntity?> = repository.observeEvent(id)
    fun observeArticle(id: String): Flow<NewsArticleEntity?> = repository.observeArticle(id)
    fun observeVideo(id: String): Flow<VideoEntity?> = repository.observeVideo(id)
    fun observeVideosForFighter(id: String): Flow<List<VideoEntity>> = repository.observeVideosForFighter(id)

    fun toggleVideoBookmark(video: VideoEntity) {
        viewModelScope.launch {
            repository.toggleVideoBookmark(video)
            _statusMessage.value = if (!video.isBookmarked) "Saved to Watch Later" else "Removed from Watch Later"
        }
    }

    fun toggleFavorite(fighter: FighterEntity) {
        viewModelScope.launch {
            repository.toggleFighterFavorite(fighter)
            val msg = if (!fighter.isFavorite) "Added ${fighter.name} to favorites" else "Removed ${fighter.name} from favorites"
            _statusMessage.value = msg
        }
    }

    fun toggleBookmark(article: NewsArticleEntity) {
        viewModelScope.launch {
            repository.toggleArticleBookmark(article)
            _statusMessage.value = if (!article.isBookmarked) "Saved to reading list" else "Removed bookmark"
        }
    }

    fun setEventReminder(event: EventEntity, enabled: Boolean, leadMinutes: Int = event.reminderLeadMinutes) {
        viewModelScope.launch {
            repository.setEventReminder(event, enabled, leadMinutes)
            _statusMessage.value = if (enabled) {
                val lead = when (leadMinutes) {
                    1440 -> "24h"
                    60 -> "1h"
                    15 -> "15m"
                    else -> "${leadMinutes}m"
                }
                "Alert set for ${event.name} ($lead before)"
            } else {
                "Alert turned off for ${event.name}"
            }
        }
    }

    fun sendTestNotification(event: EventEntity) {
        repository.sendTestAlert(event)
        _statusMessage.value = "Test fight alert sent for ${event.name}"
    }

    fun setTimeZone(zone: String) {
        viewModelScope.launch {
            repository.setTimeZone(zone)
        }
    }

    fun toggleTheme(dark: Boolean) {
        viewModelScope.launch {
            repository.setDarkTheme(dark)
        }
    }

    fun refreshLiveNews() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.refreshLiveFeed()
            _isSyncing.value = false
            _statusMessage.value = when (result) {
                is SyncResult.Success -> "Live wire synced (${result.newArticles} headlines checked)"
                is SyncResult.OfflineFallback -> result.message
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(private val repository: BeltLedgerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BeltLedgerViewModel(repository) as T
        }
    }
}
