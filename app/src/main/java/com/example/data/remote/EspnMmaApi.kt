package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class EspnNewsResponse(
    val articles: List<EspnArticleDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EspnArticleDto(
    val id: Long? = null,
    val headline: String? = null,
    val description: String? = null,
    val published: String? = null,
    val byline: String? = null,
    val links: EspnLinksDto? = null,
    val images: List<EspnImageDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnLinksDto(
    val web: EspnWebLinkDto? = null,
)

@JsonClass(generateAdapter = true)
data class EspnWebLinkDto(
    val href: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnImageDto(
    val url: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnScoreboardResponse(
    val events: List<EspnEventDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class EspnEventDto(
    val id: String? = null,
    val name: String? = null,
    val shortName: String? = null,
    val date: String? = null,
    val status: EspnStatusDto? = null,
    val venues: List<EspnVenueDto>? = null,
    val competitions: List<EspnCompetitionDto>? = null,
    val links: List<EspnEventLinkDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnEventLinkDto(
    val href: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnCompetitionDto(
    val id: String? = null,
    val date: String? = null,
    val venue: EspnVenueDto? = null,
    val status: EspnStatusDto? = null,
    val competitors: List<EspnCompetitorDto>? = null,
    val type: EspnCompTypeDto? = null,
    val details: List<EspnDetailDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnCompTypeDto(
    val abbreviation: String? = null,
    val text: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnDetailDto(
    val type: EspnCompTypeDto? = null,
)

@JsonClass(generateAdapter = true)
data class EspnStatusDto(
    val period: Int? = null,
    val displayClock: String? = null,
    val type: EspnStatusTypeDto? = null,
)

@JsonClass(generateAdapter = true)
data class EspnStatusTypeDto(
    val state: String? = null, // "pre", "in", "post"
    val completed: Boolean? = null,
    val description: String? = null,
    val detail: String? = null,
    val shortDetail: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnCompetitorDto(
    val id: String? = null,
    val winner: Boolean? = null,
    val athlete: EspnAthleteDto? = null,
    val records: List<EspnRecordDto>? = null,
)

@JsonClass(generateAdapter = true)
data class EspnAthleteDto(
    val displayName: String? = null,
    val shortName: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnRecordDto(
    val summary: String? = null,
)

@JsonClass(generateAdapter = true)
data class EspnVenueDto(
    val fullName: String? = null,
    val address: EspnAddressDto? = null,
)

@JsonClass(generateAdapter = true)
data class EspnAddressDto(
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
)

interface EspnMmaApi {
    @GET("apis/site/v2/sports/mma/ufc/news")
    suspend fun getLatestNews(): EspnNewsResponse

    @GET("apis/site/v2/sports/mma/ufc/scoreboard")
    suspend fun getScoreboard(@Query("dates") dates: String? = null): EspnScoreboardResponse

    companion object {
        private const val BASE_URL = "https://site.api.espn.com/"

        fun create(): EspnMmaApi {
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(EspnMmaApi::class.java)
        }
    }
}
