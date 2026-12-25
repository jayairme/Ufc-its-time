package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BeltLedgerDao {
    // Fighters
    @Query("SELECT * FROM fighters ORDER BY isChampion DESC, rankOrder ASC, wins DESC")
    fun observeAllFighters(): Flow<List<FighterEntity>>

    @Query("SELECT * FROM fighters WHERE isChampion = 1 ORDER BY isSpecialTitle ASC, weightLimitLbs DESC")
    fun observeChampions(): Flow<List<FighterEntity>>

    @Query("SELECT * FROM fighters WHERE isActiveContract = 1 ORDER BY isChampion DESC, rankOrder ASC, name ASC")
    fun observeActiveRoster(): Flow<List<FighterEntity>>

    @Query("SELECT * FROM fighters WHERE id = :id LIMIT 1")
    fun observeFighterById(id: String): Flow<FighterEntity?>

    @Query("SELECT COUNT(*) FROM fighters")
    suspend fun getFighterCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFighters(fighters: List<FighterEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFightersIgnoreExisting(fighters: List<FighterEntity>)

    @Query("UPDATE fighters SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFighterFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE fighters SET photoUrl = :photoUrl WHERE id = :id")
    suspend fun updateFighterPhoto(id: String, photoUrl: String)

    @Query("UPDATE fighters SET wikiTitle = :wikiTitle WHERE id = :id AND (wikiTitle IS NULL OR wikiTitle = '')")
    suspend fun updateFighterWikiTitleIfEmpty(id: String, wikiTitle: String)

    @Query("SELECT * FROM fighters")
    suspend fun getAllFightersOnce(): List<FighterEntity>

    // Fight History
    @Query("SELECT * FROM fight_history ORDER BY sortDate DESC")
    fun observeAllFights(): Flow<List<FightHistoryEntity>>

    @Query("SELECT * FROM fight_history WHERE winnerId = :fighterId OR loserId = :fighterId ORDER BY sortDate DESC")
    fun observeFightsForFighter(fighterId: String): Flow<List<FightHistoryEntity>>

    @Query("SELECT COUNT(*) FROM fight_history")
    suspend fun getFightCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFights(fights: List<FightHistoryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFightsIgnoreExisting(fights: List<FightHistoryEntity>)

    // Events
    @Query("SELECT * FROM events WHERE isUpcoming = 1 ORDER BY sortDate ASC")
    fun observeUpcomingEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE isUpcoming = 0 ORDER BY sortDate DESC")
    fun observeArchiveEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    fun observeEventById(id: String): Flow<EventEntity?>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: String): EventEntity?

    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEventsIgnoreExisting(events: List<EventEntity>)

    @Query("UPDATE events SET reminderEnabled = :enabled, reminderLeadMinutes = :leadMinutes WHERE id = :id")
    suspend fun updateEventReminder(id: String, enabled: Boolean, leadMinutes: Int)

    @Query("UPDATE events SET isUpcoming = 0 WHERE isUpcoming = 1 AND eventEpochMillis > 0 AND eventEpochMillis < :cutoffMillis")
    suspend fun markPastEventsCompleted(cutoffMillis: Long)

    // News & Interviews
    @Query("SELECT * FROM news_articles ORDER BY sortTimestamp DESC")
    fun observeAllNews(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    fun observeArticleById(id: String): Flow<NewsArticleEntity?>

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun getNewsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(articles: List<NewsArticleEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNewsIgnoreExisting(articles: List<NewsArticleEntity>)

    @Query("UPDATE news_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setArticleBookmarked(id: String, bookmarked: Boolean)

    // Videos
    @Query("SELECT * FROM videos ORDER BY isFeatured DESC, sortOrder ASC")
    fun observeAllVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE id = :id LIMIT 1")
    fun observeVideoById(id: String): Flow<VideoEntity?>

    @Query("SELECT * FROM videos WHERE relatedFighterIds LIKE '%' || :fighterId || '%' ORDER BY sortOrder ASC")
    fun observeVideosForFighter(fighterId: String): Flow<List<VideoEntity>>

    @Query("SELECT COUNT(*) FROM videos")
    suspend fun getVideoCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Query("UPDATE videos SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setVideoBookmarked(id: String, bookmarked: Boolean)

    // UFC Organization, Leadership & Crew
    @Query("SELECT * FROM org_members ORDER BY sortOrder ASC, name ASC")
    fun observeAllOrgMembers(): Flow<List<OrgMemberEntity>>

    @Query("SELECT * FROM org_members")
    suspend fun getAllOrgMembersOnce(): List<OrgMemberEntity>

    @Query("SELECT COUNT(*) FROM org_members")
    suspend fun getOrgMemberCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrgMembers(members: List<OrgMemberEntity>)

    @Query("UPDATE org_members SET photoUrl = :photoUrl WHERE id = :id")
    suspend fun updateOrgMemberPhoto(id: String, photoUrl: String)
}
