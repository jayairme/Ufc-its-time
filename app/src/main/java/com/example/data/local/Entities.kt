package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fighters")
data class FighterEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nickname: String,
    val division: String,
    val weightLimitLbs: Int,
    val gender: String, // "Men", "Women"
    val rankLabel: String, // "C", "BMF", "#1", "#2", ... "UR", "LEGEND"
    val rankOrder: Int, // 0 for champ, 1..15 for contenders, 99 unranked
    val isChampion: Boolean,
    val isSpecialTitle: Boolean = false,
    val isActiveContract: Boolean = true,
    val p4pRank: Int? = null,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val noContests: Int = 0,
    val winsKo: Int,
    val winsSub: Int,
    val winsDec: Int,
    val ufcRecord: String,
    val currentStreak: String, // e.g., "W5", "L1"
    val height: String,
    val reach: String,
    val stance: String,
    val age: Int,
    val country: String,
    val flagCode: String,
    val fightingOutOf: String,
    val gym: String,
    val fightingStyle: String,
    val ufcDebutYear: Int,
    val titleWonDate: String = "",
    val titleDefenses: Int = 0,
    val bio: String,
    val recentHighlight: String,
    val isFavorite: Boolean = false,
    val accentHex: Long = 0xFFE5B84B,
    val photoUrl: String = "",
    val wikiTitle: String = "",
) {
    val totalProFights: Int get() = wins + losses + draws + noContests
    val recordString: String
        get() = if (noContests > 0) "$wins-$losses-$draws ($noContests NC)" else "$wins-$losses-$draws"
    val finishRatePct: Int
        get() = if (wins > 0) (((winsKo + winsSub).toFloat() / wins) * 100).toInt() else 0
}

@Entity(tableName = "fight_history")
data class FightHistoryEntity(
    @PrimaryKey val id: String,
    val eventName: String,
    val eventNumber: Int?, // e.g. 1, 100, 200, 335
    val era: String, // "1993–1999", "2000–2009", "2010–2019", "2020–2024", "2025–2026"
    val dateLabel: String,
    val sortDate: String, // ISO yyyy-MM-dd for chronological sorting
    val venue: String,
    val city: String,
    val division: String,
    val winnerName: String,
    val winnerId: String?,
    val loserName: String,
    val loserId: String?,
    val resultType: String, // "KO/TKO", "Submission", "Decision", "Draw", "No Contest"
    val methodDetail: String, // e.g., "KO (Punch)", "Submission (Rear-Naked Choke)", "Decision (Unanimous)"
    val round: Int,
    val time: String,
    val isTitleBout: Boolean,
    val titleDescription: String = "",
    val bonusTag: String = "", // "FOTN", "POTN", "Historic"
    val summary: String,
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subtitle: String,
    val dateLabel: String,
    val sortDate: String,
    val eventEpochMillis: Long, // Main card start UTC millis
    val earlyPrelimsEt: String,
    val prelimsEt: String,
    val mainCardEt: String,
    val venue: String,
    val city: String,
    val isUpcoming: Boolean,
    val isNumbered: Boolean,
    val era: String,
    val watchPrimary: String, // e.g., "Paramount+ (Included)"
    val watchBroadcast: String, // e.g., "CBS Simulcast + Paramount+ Premium"
    val watchPrelims: String, // e.g., "Paramount+ Essential & Premium"
    val watchNotes: String,
    val mainEventHeadline: String,
    val coMainHeadline: String,
    val featuredBoutLines: String, // Pipe-separated bouts for detail card
    val attendance: String = "",
    val reminderEnabled: Boolean = false,
    val reminderLeadMinutes: Int = 60,
    val sourceUrl: String = "",
)

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // "Breaking", "Interview", "Analysis", "Presser"
    val author: String,
    val source: String,
    val publishedLabel: String,
    val sortTimestamp: Long,
    val readTimeMinutes: Int,
    val summary: String,
    val body: String,
    val pullQuote: String = "",
    val quoteAttribution: String = "",
    val relatedFighterIds: String = "", // comma-separated IDs
    val imageUrl: String = "",
    val sourceUrl: String = "",
    val isBookmarked: Boolean = false,
)

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // "Full Fight", "Highlight", "Presser", "Interview", "Backstory"
    val durationLabel: String,
    val eventName: String,
    val publishedLabel: String,
    val sourceChannel: String,
    val youtubeVideoId: String = "",
    val watchUrl: String,
    val thumbnailArtKey: String = "hero", // "hero", "event", "archive", "news"
    val description: String,
    val relatedFighterIds: String = "", // comma-separated IDs
    val relatedBoutId: String? = null,
    val isBookmarked: Boolean = false,
    val isFeatured: Boolean = false,
    val sortOrder: Int = 0,
)

@Entity(tableName = "org_members")
data class OrgMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String,
    val department: String, // "Organization", "Leadership", "Matchmaking", "Broadcast", "Officials"
    val tenure: String,
    val location: String,
    val bio: String,
    val highlightFact: String,
    val wikiTitle: String = "",
    val photoUrl: String = "",
    val isLandmark: Boolean = false,
    val sortOrder: Int = 0,
)
