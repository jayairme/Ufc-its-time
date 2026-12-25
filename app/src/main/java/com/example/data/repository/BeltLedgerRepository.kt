package com.example.data.repository

import android.content.Context
import com.example.data.local.BeltLedgerDao
import com.example.data.local.EventEntity
import com.example.data.local.FightHistoryEntity
import com.example.data.local.FighterEntity
import com.example.data.local.NewsArticleEntity
import com.example.data.local.OrgMemberEntity
import com.example.data.local.SeedChampionsAndRoster
import com.example.data.local.SeedHistoryAndEvents
import com.example.data.local.SeedLegendsArchive
import com.example.data.local.SeedNewsAndInterviews
import com.example.data.local.SeedOrgAndPhotos
import com.example.data.local.SeedVideos
import com.example.data.local.VideoEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPrefsDataStore
import com.example.data.remote.EspnMmaApi
import com.example.data.remote.WikimediaPhotoApi
import com.example.notifications.FightAlertScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface SyncResult {
    data class Success(
        val newArticles: Int,
        val newEvents: Int,
        val newFights: Int = 0,
        val updatedPhotos: Int = 0,
    ) : SyncResult
    data class OfflineFallback(val message: String) : SyncResult
}

sealed interface PhotoSyncResult {
    data class Success(val updatedCount: Int) : PhotoSyncResult
    data class Offline(val message: String) : PhotoSyncResult
}

data class AllTimeFighterBio(
    val pageId: Long,
    val title: String,
    val extract: String,
    val photoUrl: String,
    val wikiUrl: String,
)

sealed interface WikiSearchResult {
    data class Success(val items: List<AllTimeFighterBio>) : WikiSearchResult
    data class Error(val message: String) : WikiSearchResult
}

class BeltLedgerRepository(
    private val context: Context,
    private val dao: BeltLedgerDao,
    private val prefs: UserPrefsDataStore,
    private val api: EspnMmaApi,
    private val photoApi: WikimediaPhotoApi,
) {
    val champions: Flow<List<FighterEntity>> = dao.observeChampions()
    val activeRoster: Flow<List<FighterEntity>> = dao.observeActiveRoster()
    val allFighters: Flow<List<FighterEntity>> = dao.observeAllFighters()
    val allFights: Flow<List<FightHistoryEntity>> = dao.observeAllFights()
    val upcomingEvents: Flow<List<EventEntity>> = dao.observeUpcomingEvents()
    val archiveEvents: Flow<List<EventEntity>> = dao.observeArchiveEvents()
    val newsArticles: Flow<List<NewsArticleEntity>> = dao.observeAllNews()
    val videos: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val orgMembers: Flow<List<OrgMemberEntity>> = dao.observeAllOrgMembers()
    val userPreferences: Flow<UserPreferences> = prefs.preferences

    fun observeFighter(id: String): Flow<FighterEntity?> = dao.observeFighterById(id)
    fun observeFightsForFighter(id: String): Flow<List<FightHistoryEntity>> = dao.observeFightsForFighter(id)
    fun observeEvent(id: String): Flow<EventEntity?> = dao.observeEventById(id)
    fun observeArticle(id: String): Flow<NewsArticleEntity?> = dao.observeArticleById(id)
    fun observeVideo(id: String): Flow<VideoEntity?> = dao.observeVideoById(id)
    fun observeVideosForFighter(id: String): Flow<List<VideoEntity>> = dao.observeVideosForFighter(id)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.getFighterCount() == 0) {
            val seededFighters = SeedChampionsAndRoster.fighters.map { f ->
                f.copy(wikiTitle = SeedOrgAndPhotos.fighterWikiTitles[f.id].orEmpty())
            }
            dao.insertFighters(seededFighters)
        } else {
            SeedOrgAndPhotos.fighterWikiTitles.forEach { (id, title) ->
                dao.updateFighterWikiTitleIfEmpty(id, title)
            }
        }
        // Always top up classic UFC 1 (1993) to present legends without overwriting saved favorites/photos
        dao.insertFightersIgnoreExisting(SeedLegendsArchive.legends)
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
        if (dao.getOrgMemberCount() == 0) {
            dao.insertOrgMembers(SeedOrgAndPhotos.orgMembers)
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
    suspend fun setAutoSyncEnabled(enabled: Boolean) = prefs.setAutoSyncEnabled(enabled)

    suspend fun shouldAutoSync(intervalMillis: Long = TWELVE_HOURS_MILLIS): Boolean = withContext(Dispatchers.IO) {
        val current = prefs.preferences.first()
        current.autoSyncEnabled && (System.currentTimeMillis() - current.lastSyncMillis) >= intervalMillis
    }

    companion object {
        const val TWELVE_HOURS_MILLIS = 12L * 60L * 60L * 1000L
    }

    /**
     * Batch-resolves publicly licensed Wikimedia Commons photos via the Wikipedia Action API
     * for fighters, UFC President Dana White, executives, broadcasters, officials, and venues.
     * Results are persisted in Room so photos load instantly on future launches.
     */
    suspend fun syncAllPhotos(force: Boolean = false): PhotoSyncResult = withContext(Dispatchers.IO) {
        try {
            val fighters = dao.getAllFightersOnce().filter {
                val title = it.wikiTitle.ifBlank { SeedOrgAndPhotos.fighterWikiTitles[it.id].orEmpty() }
                title.isNotBlank() && (force || it.photoUrl.isBlank())
            }
            val orgs = dao.getAllOrgMembersOnce().filter {
                it.wikiTitle.isNotBlank() && (force || it.photoUrl.isBlank())
            }

            if (fighters.isEmpty() && orgs.isEmpty()) {
                return@withContext PhotoSyncResult.Success(updatedCount = 0)
            }

            data class PhotoTarget(val id: String, val isOrg: Boolean, val wikiTitle: String)
            val targets = buildList {
                fighters.forEach { f ->
                    val title = f.wikiTitle.ifBlank { SeedOrgAndPhotos.fighterWikiTitles[f.id].orEmpty() }
                    add(PhotoTarget(f.id, isOrg = false, wikiTitle = title))
                }
                orgs.forEach { m ->
                    add(PhotoTarget(m.id, isOrg = true, wikiTitle = m.wikiTitle))
                }
            }

            var updated = 0
            targets.chunked(40).forEach { chunk ->
                val titlesParam = chunk.joinToString("|") { it.wikiTitle }
                val resp = photoApi.fetchPageImages(titlesPipeSeparated = titlesParam)
                val body = resp.query ?: return@forEach

                val normalizedMap = body.normalized.orEmpty()
                    .mapNotNull { m -> if (m.from != null && m.to != null) m.from.lowercase() to m.to else null }
                    .toMap()
                val redirectMap = body.redirects.orEmpty()
                    .mapNotNull { m -> if (m.from != null && m.to != null) m.from.lowercase() to m.to else null }
                    .toMap()
                val pageImages = body.pages.orEmpty()
                    .mapNotNull { page ->
                        val title = page.title ?: return@mapNotNull null
                        val src = page.thumbnail?.source?.trim().orEmpty()
                        if (isValidRasterPhotoUrl(src)) title.lowercase() to src else null
                    }
                    .toMap()

                chunk.forEach { target ->
                    var current = target.wikiTitle
                    repeat(5) {
                        val nextNorm = normalizedMap[current.lowercase()]
                        if (nextNorm != null) current = nextNorm
                        val nextRedir = redirectMap[current.lowercase()]
                        if (nextRedir != null) current = nextRedir
                    }
                    val url = pageImages[current.lowercase()] ?: pageImages[target.wikiTitle.lowercase()]
                    if (!url.isNullOrBlank()) {
                        if (target.isOrg) {
                            dao.updateOrgMemberPhoto(target.id, url)
                        } else {
                            dao.updateFighterPhoto(target.id, url)
                        }
                        updated++
                    }
                }
            }

            PhotoSyncResult.Success(updatedCount = updated)
        } catch (e: Exception) {
            PhotoSyncResult.Offline("Could not refresh photos (check internet connection).")
        }
    }

    private fun isValidRasterPhotoUrl(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val lower = url.lowercase().substringBefore('?')
        return !lower.endsWith(".svg") && (
            lower.endsWith(".jpg") ||
                lower.endsWith(".jpeg") ||
                lower.endsWith(".png") ||
                lower.endsWith(".webp") ||
                lower.contains(".svg.png")
            )
    }

    /**
     * Live search across English Wikipedia for any fighter who has ever competed in the UFC
     * (from UFC 1 in 1993 to present), returning real photos, plain-text bios, and full article links.
     */
    suspend fun searchAllTimeUfcFighters(rawQuery: String): WikiSearchResult = withContext(Dispatchers.IO) {
        val cleaned = rawQuery.trim()
        if (cleaned.length < 2) {
            return@withContext WikiSearchResult.Success(emptyList())
        }
        try {
            val primaryQuery = "\"$cleaned\" UFC \"mixed martial\""
            var pages = photoApi.searchFighterBios(searchQuery = primaryQuery)
                .query?.pages.orEmpty()
                .sortedBy { it.index ?: Int.MAX_VALUE }

            if (pages.size < 2) {
                pages = photoApi.searchFighterBios(searchQuery = "$cleaned UFC fighter")
                    .query?.pages.orEmpty()
                    .sortedBy { it.index ?: Int.MAX_VALUE }
            }

            val mapped = pages.mapNotNull { page ->
                val pageId = page.pageid ?: return@mapNotNull null
                val title = page.title?.trim().orEmpty()
                val extract = page.extract?.trim().orEmpty()
                if (title.isEmpty() || extract.isEmpty()) return@mapNotNull null
                val lowerTitle = title.lowercase()
                val lowerExtract = extract.lowercase()
                // Skip event recap / list pages unless they look like an actual fighter bio
                if (lowerTitle.startsWith("list of ") || lowerTitle.startsWith("ufc ") && lowerTitle.any { it.isDigit() }) {
                    return@mapNotNull null
                }
                val looksLikeFighter = lowerExtract.contains("mixed martial") ||
                    lowerExtract.contains("ufc") ||
                    lowerExtract.contains("ultimate fighting championship") ||
                    lowerExtract.contains("fighter") ||
                    lowerExtract.contains("kickbox") ||
                    lowerExtract.contains("jiu-jitsu") ||
                    lowerExtract.contains("wrestler")
                if (!looksLikeFighter) return@mapNotNull null

                val thumb = page.thumbnail?.source?.trim().orEmpty()
                val safePhoto = if (isValidRasterPhotoUrl(thumb)) thumb else ""
                val url = page.fullUrl?.takeIf { it.startsWith("https://") }
                    ?: "https://en.wikipedia.org/wiki/${title.replace(' ', '_')}"

                AllTimeFighterBio(
                    pageId = pageId,
                    title = title,
                    extract = extract,
                    photoUrl = safePhoto,
                    wikiUrl = url,
                )
            }

            WikiSearchResult.Success(mapped)
        } catch (e: Exception) {
            WikiSearchResult.Error("Unable to search live UFC archive (check internet connection).")
        }
    }

    /**
     * Saves any fighter discovered via live all-time Wikipedia search into the local Room DB
     * so their bio & portrait remain accessible offline inside the app.
     */
    suspend fun saveAllTimeFighterLocally(bio: AllTimeFighterBio): FighterEntity = withContext(Dispatchers.IO) {
        val cleanName = bio.title.substringBefore(" (").trim()
        val id = "wiki-${bio.pageId}"
        val debutYear = Regex("""\b(199[3-9]|20[0-2][0-9])\b""").find(bio.extract)?.value?.toIntOrNull() ?: 2000
        val recordMatch = Regex("""\b(\d{1,2})[-–](\d{1,2})(?:[-–](\d{1,2}))?\b""").find(bio.extract)
        val wins = recordMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val losses = recordMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        val draws = recordMatch?.groupValues?.getOrNull(3)?.toIntOrNull() ?: 0

        val entity = FighterEntity(
            id = id,
            name = cleanName,
            nickname = "UFC Archive",
            division = detectDivision(bio.extract),
            weightLimitLbs = 0,
            gender = if (bio.extract.contains(" she ", ignoreCase = true) || bio.extract.contains("women's", ignoreCase = true)) "Women" else "Men",
            rankLabel = "ARCHIVE",
            rankOrder = 150,
            isChampion = false,
            isActiveContract = false,
            wins = wins,
            losses = losses,
            draws = draws,
            winsKo = 0,
            winsSub = 0,
            winsDec = 0,
            ufcRecord = "See Bio",
            currentStreak = "ARCHIVE",
            height = "—",
            reach = "—",
            stance = "—",
            age = 0,
            country = "UFC Archive",
            flagCode = "WW",
            fightingOutOf = "UFC 1–Present",
            gym = "Wikipedia Archive",
            fightingStyle = "Mixed Martial Arts",
            ufcDebutYear = debutYear,
            bio = bio.extract,
            recentHighlight = "Saved from live All-Time UFC archive.",
            isFavorite = true,
            photoUrl = bio.photoUrl,
            wikiTitle = bio.title,
        )
        dao.insertFighters(listOf(entity))
        entity
    }

    private fun detectDivision(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("strawweight") -> "Strawweight"
            lower.contains("flyweight") -> "Flyweight"
            lower.contains("bantamweight") -> "Bantamweight"
            lower.contains("featherweight") -> "Featherweight"
            lower.contains("lightweight") -> "Lightweight"
            lower.contains("welterweight") -> "Welterweight"
            lower.contains("middleweight") -> "Middleweight"
            lower.contains("light heavyweight") -> "Light Heavyweight"
            lower.contains("heavyweight") -> "Heavyweight"
            else -> "Openweight / MMA"
        }
    }

    suspend fun refreshLiveFeed(refreshPhotos: Boolean = true): SyncResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        var syncedArticles = 0
        var syncedEvents = 0
        var syncedFights = 0
        var updatedPhotos = 0
        var hadAnySuccess = false

        // 1. Automatically move finished upcoming events into the History archive (8h after start)
        runCatching {
            val eightHoursAgo = now - (8L * 60L * 60L * 1000L)
            dao.markPastEventsCompleted(eightHoursAgo)
        }

        // 2. Sync live MMA news & app info headlines
        runCatching {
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
                    sortTimestamp = now - (idx * 60_000L),
                    readTimeMinutes = 3,
                    summary = desc,
                    body = "$desc\n\nLive headline pulled automatically from the public MMA wire. Tap the source link below for full coverage and video clips.",
                    imageUrl = dto.images?.firstOrNull()?.url.orEmpty(),
                    sourceUrl = dto.links?.web?.href.orEmpty(),
                )
            }
            if (mappedArticles.isNotEmpty()) {
                dao.insertNewsIgnoreExisting(mappedArticles)
            }
            syncedArticles = mappedArticles.size
            hadAnySuccess = true
        }

        // 3. Sync live UFC events & completed fight results from ESPN public scoreboard
        runCatching {
            val fighterIdByName = dao.getAllFightersOnce().associate { it.name.lowercase() to it.id }
            val scoreboard = api.getScoreboard()
            val liveEvents = mutableListOf<EventEntity>()
            val liveFights = mutableListOf<FightHistoryEntity>()

            val dateDisplayFmt = SimpleDateFormat("MMM d, yyyy", Locale.US)
            val isoDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val etTimeFmt = SimpleDateFormat("h:mm a", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("America/New_York")
            }

            scoreboard.events.forEach { dto ->
                val rawId = dto.id?.trim().orEmpty()
                val rawName = dto.name?.trim().orEmpty()
                if (rawId.isEmpty() || rawName.isEmpty()) return@forEach

                val epochMillis = parseIsoUtcMillis(dto.date)
                val eventDate = if (epochMillis > 0L) Date(epochMillis) else Date(now)
                val dateLabel = dateDisplayFmt.format(eventDate)
                val sortDate = isoDateFmt.format(eventDate)
                val yearStr = sortDate.take(4)
                val yearInt = yearStr.toIntOrNull() ?: 2026
                val era = when {
                    yearInt >= 2025 -> "2025–2026"
                    yearInt >= 2020 -> "2020–2024"
                    yearInt >= 2010 -> "2010–2019"
                    yearInt >= 2000 -> "2000–2009"
                    else -> "1993–1999"
                }

                val comps = dto.competitions.orEmpty()
                val firstVenue = dto.venues?.firstOrNull() ?: comps.firstOrNull()?.venue
                val venueName = firstVenue?.fullName?.trim().takeUnless { it.isNullOrEmpty() } ?: "TBA Arena"
                val cityParts = listOfNotNull(
                    firstVenue?.address?.city?.trim()?.takeIf { it.isNotEmpty() },
                    firstVenue?.address?.state?.trim()?.takeIf { it.isNotEmpty() }
                        ?: firstVenue?.address?.country?.trim()?.takeIf { it.isNotEmpty() },
                )
                val cityLabel = if (cityParts.isNotEmpty()) cityParts.joinToString(", ") else "Location TBA"

                val eventCompleted = dto.status?.type?.completed == true ||
                    dto.status?.type?.state == "post" ||
                    (epochMillis > 0L && epochMillis < now - (8L * 60L * 60L * 1000L))

                val boutLines = comps.mapNotNull { comp ->
                    val names = comp.competitors.orEmpty()
                        .mapNotNull { it.athlete?.displayName?.trim()?.takeIf { n -> n.isNotEmpty() } }
                    if (names.size >= 2) "${names[0]} vs. ${names[1]}" else null
                }

                val mainHeadline = boutLines.firstOrNull() ?: (dto.shortName ?: rawName)
                val coMainHeadline = boutLines.getOrNull(1).orEmpty()
                val isNumbered = Regex("""UFC\s+\d+""", RegexOption.IGNORE_CASE).containsMatchIn(rawName)
                val mainCardEt = if (epochMillis > 0L) "${etTimeFmt.format(eventDate)} ET" else "10:00 PM ET"
                val sourceUrl = dto.links?.firstOrNull()?.href.orEmpty()

                liveEvents.add(
                    EventEntity(
                        id = "espn-$rawId",
                        name = rawName,
                        subtitle = if (eventCompleted) "Live Wire Result" else "Auto-Synced Fight Card",
                        dateLabel = dateLabel,
                        sortDate = sortDate,
                        eventEpochMillis = epochMillis,
                        earlyPrelimsEt = "6:00 PM ET",
                        prelimsEt = "8:00 PM ET",
                        mainCardEt = mainCardEt,
                        venue = venueName,
                        city = cityLabel,
                        isUpcoming = !eventCompleted,
                        isNumbered = isNumbered,
                        era = era,
                        watchPrimary = "Paramount+ (Live Stream)",
                        watchBroadcast = if (isNumbered) "CBS / Paramount+" else "Paramount+",
                        watchPrelims = "Paramount+ Prelims",
                        watchNotes = "Automatically updated every 12 hours from the live ESPN MMA scoreboard.",
                        mainEventHeadline = mainHeadline,
                        coMainHeadline = coMainHeadline,
                        featuredBoutLines = boutLines.take(8).joinToString("|"),
                        sourceUrl = sourceUrl,
                    ),
                )

                // Record completed bouts into fight history archive
                comps.forEachIndexed { idx, comp ->
                    val compDone = comp.status?.type?.completed == true || comp.status?.type?.state == "post"
                    val competitors = comp.competitors.orEmpty()
                    if (!compDone || competitors.size < 2) return@forEachIndexed

                    val winnerDto = competitors.firstOrNull { it.winner == true } ?: competitors[0]
                    val loserDto = competitors.firstOrNull { it !== winnerDto } ?: competitors[1]
                    val winnerName = winnerDto.athlete?.displayName?.trim().orEmpty()
                    val loserName = loserDto.athlete?.displayName?.trim().orEmpty()
                    if (winnerName.isEmpty() || loserName.isEmpty()) return@forEachIndexed

                    val detailText = comp.status?.type?.detail?.trim()
                        .takeUnless { it.isNullOrEmpty() }
                        ?: comp.status?.type?.description?.trim()
                        ?: "Final"
                    val lowerDetail = detailText.lowercase()
                    val resultType = when {
                        competitors.none { it.winner == true } -> "Draw"
                        lowerDetail.contains("ko") || lowerDetail.contains("tko") -> "KO/TKO"
                        lowerDetail.contains("sub") -> "Submission"
                        lowerDetail.contains("dec") -> "Decision"
                        else -> "Decision"
                    }
                    val round = comp.status?.period ?: 3
                    val clock = comp.status?.displayClock?.trim().takeUnless { it.isNullOrEmpty() } ?: "5:00"
                    val compId = comp.id?.trim().takeUnless { it.isNullOrEmpty() } ?: "${rawId}_$idx"
                    val division = comp.type?.text?.trim().takeUnless { it.isNullOrEmpty() } ?: "MMA Bout"
                    val eventNum = Regex("""UFC\s+(\d+)""", RegexOption.IGNORE_CASE)
                        .find(rawName)?.groupValues?.getOrNull(1)?.toIntOrNull()

                    liveFights.add(
                        FightHistoryEntity(
                            id = "espn-fight-$compId",
                            eventName = rawName,
                            eventNumber = eventNum,
                            era = era,
                            dateLabel = dateLabel,
                            sortDate = sortDate,
                            venue = venueName,
                            city = cityLabel,
                            division = division,
                            winnerName = winnerName,
                            winnerId = fighterIdByName[winnerName.lowercase()],
                            loserName = loserName,
                            loserId = fighterIdByName[loserName.lowercase()],
                            resultType = resultType,
                            methodDetail = detailText,
                            round = round,
                            time = clock,
                            isTitleBout = division.contains("title", ignoreCase = true) || division.contains("championship", ignoreCase = true),
                            titleDescription = if (division.contains("title", ignoreCase = true)) division else "",
                            bonusTag = "",
                            summary = "Synced live result from $rawName: $winnerName def. $loserName ($detailText, R$round $clock).",
                        ),
                    )
                }
            }

            if (liveEvents.isNotEmpty()) {
                dao.insertEventsIgnoreExisting(liveEvents)
            }
            if (liveFights.isNotEmpty()) {
                dao.insertFightsIgnoreExisting(liveFights)
            }
            syncedEvents = liveEvents.size
            syncedFights = liveFights.size
            hadAnySuccess = true
        }

        // 4. Fill in any missing fighter/org photos
        if (refreshPhotos) {
            val photoRes = syncAllPhotos(force = false)
            if (photoRes is PhotoSyncResult.Success) {
                updatedPhotos = photoRes.updatedCount
            }
        }

        if (hadAnySuccess) {
            val summary = "$syncedEvents events • $syncedFights fights • $syncedArticles headlines"
            prefs.setLastSync(now, summary)
            SyncResult.Success(
                newArticles = syncedArticles,
                newEvents = syncedEvents,
                newFights = syncedFights,
                updatedPhotos = updatedPhotos,
            )
        } else {
            SyncResult.OfflineFallback("Showing saved UFC ledger (live feed unavailable offline).")
        }
    }

    private fun parseIsoUtcMillis(raw: String?): Long {
        if (raw.isNullOrBlank()) return 0L
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        )
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(raw.trim())?.time
            }.getOrNull()
            if (parsed != null && parsed > 0L) return parsed
        }
        return 0L
    }
}
