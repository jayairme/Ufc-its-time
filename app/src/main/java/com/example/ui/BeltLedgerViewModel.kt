package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.FightAudioEngine
import com.example.audio.FightSfx
import com.example.audio.VoiceStyle
import com.example.data.local.EventEntity
import com.example.data.local.FightHistoryEntity
import com.example.data.local.FighterEntity
import com.example.data.local.NewsArticleEntity
import com.example.data.local.OrgMemberEntity
import com.example.data.local.VideoEntity
import com.example.data.preferences.UserPreferences
import com.example.data.repository.AllTimeFighterBio
import com.example.data.repository.BeltLedgerRepository
import com.example.data.repository.PhotoSyncResult
import com.example.data.repository.SyncResult
import com.example.data.repository.WikiSearchResult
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
    val orgMembers: List<OrgMemberEntity> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val isSyncing: Boolean = false,
    val isSyncingPhotos: Boolean = false,
    val statusMessage: String? = null,
)

class BeltLedgerViewModel(
    private val repository: BeltLedgerRepository,
    private val audioEngine: FightAudioEngine? = null,
) : ViewModel() {

    val soundEnabled: StateFlow<Boolean> = audioEngine?.soundEnabled ?: MutableStateFlow(true)
    val activeClipLabel: StateFlow<String?> = audioEngine?.activeClipLabel ?: MutableStateFlow(null)

    fun playSoundClip(
        sfx: FightSfx,
        callout: String? = null,
        label: String = sfx.label,
        voiceStyle: VoiceStyle = VoiceStyle.UFC_ANNOUNCER,
    ) {
        audioEngine?.playClip(sfx, callout, label, voiceStyle)
    }

    fun toggleSoundMute() {
        audioEngine?.toggleSound()
        val enabled = audioEngine?.soundEnabled?.value ?: true
        _statusMessage.value = if (enabled) "Fight Night SFX turned ON" else "Fight Night SFX muted"
    }

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isSyncingPhotos = MutableStateFlow(false)
    val isSyncingPhotos: StateFlow<Boolean> = _isSyncingPhotos.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _seeded = MutableStateFlow(false)

    // Filter state holders
    val champFilter = MutableStateFlow(ChampFilter.ALL)
    val rosterTab = MutableStateFlow(0) // 0 = Active, 1 = All-Time 1993–Now, 2 = UFC Org & Team
    val rosterQuery = MutableStateFlow("")
    val rosterDivision = MutableStateFlow("All")
    val rosterSort = MutableStateFlow(RosterSort.RANK)
    val rosterFavoritesOnly = MutableStateFlow(false)

    val allTimeEraFilter = MutableStateFlow("All Eras")
    val allTimeQuery = MutableStateFlow("")
    private val _allTimeResults = MutableStateFlow<List<AllTimeFighterBio>>(emptyList())
    val allTimeResults: StateFlow<List<AllTimeFighterBio>> = _allTimeResults.asStateFlow()
    private val _isSearchingAllTime = MutableStateFlow(false)
    val isSearchingAllTime: StateFlow<Boolean> = _isSearchingAllTime.asStateFlow()
    private val _allTimeError = MutableStateFlow<String?>(null)
    val allTimeError: StateFlow<String?> = _allTimeError.asStateFlow()
    private val _hasSearchedAllTime = MutableStateFlow(false)
    val hasSearchedAllTime: StateFlow<Boolean> = _hasSearchedAllTime.asStateFlow()

    val orgDepartment = MutableStateFlow("All")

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
            // Automatically fetch & cache real Wikimedia photos for fighters, UFC HQ, president & staff
            _isSyncingPhotos.value = true
            repository.syncAllPhotos(force = false)
            _isSyncingPhotos.value = false
            // If 12+ hours have passed since the last live sync, automatically refresh fights, events & info
            if (repository.shouldAutoSync()) {
                _isSyncing.value = true
                repository.refreshLiveFeed(refreshPhotos = false)
                _isSyncing.value = false
            }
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
            repository.orgMembers,
            combine(
                repository.userPreferences,
                _isSyncing,
                _isSyncingPhotos,
                _statusMessage,
            ) { prefs, sync, syncPhotos, msg ->
                PrefsAndStatus(prefs, sync, syncPhotos, msg)
            },
        ) { archive, news, videos, orgMembers, extra ->
            SecondaryBundle(archive, news, videos, orgMembers, extra)
        }
    ) { primary, secondary ->
        primary.copy(
            archiveEvents = secondary.archiveEvents,
            news = secondary.news,
            videos = secondary.videos,
            orgMembers = secondary.orgMembers,
            prefs = secondary.extra.prefs,
            isSyncing = secondary.extra.isSyncing,
            isSyncingPhotos = secondary.extra.isSyncingPhotos,
            statusMessage = secondary.extra.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private data class PrefsAndStatus(
        val prefs: UserPreferences,
        val isSyncing: Boolean,
        val isSyncingPhotos: Boolean,
        val statusMessage: String?,
    )

    private data class SecondaryBundle(
        val archiveEvents: List<EventEntity>,
        val news: List<NewsArticleEntity>,
        val videos: List<VideoEntity>,
        val orgMembers: List<OrgMemberEntity>,
        val extra: PrefsAndStatus,
    )

    fun observeFighter(id: String): Flow<FighterEntity?> = repository.observeFighter(id)
    fun observeFightsForFighter(id: String): Flow<List<FightHistoryEntity>> = repository.observeFightsForFighter(id)
    fun observeEvent(id: String): Flow<EventEntity?> = repository.observeEvent(id)
    fun observeArticle(id: String): Flow<NewsArticleEntity?> = repository.observeArticle(id)
    fun observeVideo(id: String): Flow<VideoEntity?> = repository.observeVideo(id)
    fun observeVideosForFighter(id: String): Flow<List<VideoEntity>> = repository.observeVideosForFighter(id)

    fun refreshPhotos(force: Boolean = true) {
        if (_isSyncingPhotos.value) return
        viewModelScope.launch {
            _isSyncingPhotos.value = true
            val result = repository.syncAllPhotos(force = force)
            _isSyncingPhotos.value = false
            _statusMessage.value = when (result) {
                is PhotoSyncResult.Success -> "Photos synced (${result.updatedCount} updated)"
                is PhotoSyncResult.Offline -> result.message
            }
        }
    }

    fun searchAllTimeFighters(query: String = allTimeQuery.value) {
        val cleaned = query.trim()
        allTimeQuery.value = cleaned
        if (cleaned.length < 2) {
            _allTimeResults.value = emptyList()
            _allTimeError.value = null
            _hasSearchedAllTime.value = false
            return
        }
        viewModelScope.launch {
            _isSearchingAllTime.value = true
            _allTimeError.value = null
            _hasSearchedAllTime.value = true
            when (val res = repository.searchAllTimeUfcFighters(cleaned)) {
                is WikiSearchResult.Success -> _allTimeResults.value = res.items
                is WikiSearchResult.Error -> {
                    _allTimeResults.value = emptyList()
                    _allTimeError.value = res.message
                }
            }
            _isSearchingAllTime.value = false
        }
    }

    fun clearAllTimeSearch() {
        allTimeQuery.value = ""
        _allTimeResults.value = emptyList()
        _allTimeError.value = null
        _hasSearchedAllTime.value = false
    }

    fun saveAllTimeFighter(bio: AllTimeFighterBio) {
        viewModelScope.launch {
            val saved = repository.saveAllTimeFighterLocally(bio)
            _statusMessage.value = "Saved ${saved.name} to your offline UFC archive"
        }
    }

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

    fun toggleAutoSync(enabled: Boolean, context: android.content.Context) {
        viewModelScope.launch {
            repository.setAutoSyncEnabled(enabled)
            if (enabled) {
                com.example.sync.AutoSyncScheduler.scheduleEvery12Hours(context)
                _statusMessage.value = "Auto-sync ON: updates every 12 hours"
            } else {
                com.example.sync.AutoSyncScheduler.cancel(context)
                _statusMessage.value = "Auto-sync paused (manual refresh available)"
            }
        }
    }

    fun refreshLiveNews() {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.refreshLiveFeed(refreshPhotos = true)
            _isSyncing.value = false
            _statusMessage.value = when (result) {
                is SyncResult.Success -> "Synced ${result.newEvents} events, ${result.newFights} fights & ${result.newArticles} headlines"
                is SyncResult.OfflineFallback -> result.message
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    class Factory(
        private val repository: BeltLedgerRepository,
        private val audioEngine: FightAudioEngine? = null,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BeltLedgerViewModel(repository, audioEngine) as T
        }
    }
}
