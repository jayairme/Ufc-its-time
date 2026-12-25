package com.example.data.remote

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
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
    val venues: List<EspnVenueDto>? = null,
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
    suspend fun getScoreboard(): EspnScoreboardResponse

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
