package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class WikiQueryResponse(
    val query: WikiQueryBody? = null,
)

@JsonClass(generateAdapter = true)
data class WikiQueryBody(
    val normalized: List<WikiTitleMap>? = null,
    val redirects: List<WikiTitleMap>? = null,
    val pages: List<WikiPageDto>? = null,
)

@JsonClass(generateAdapter = true)
data class WikiTitleMap(
    val from: String? = null,
    val to: String? = null,
)

@JsonClass(generateAdapter = true)
data class WikiPageDto(
    val pageid: Long? = null,
    val title: String? = null,
    val index: Int? = null,
    val thumbnail: WikiImageDto? = null,
    val original: WikiImageDto? = null,
    val extract: String? = null,
    @Json(name = "fullurl") val fullUrl: String? = null,
)

@JsonClass(generateAdapter = true)
data class WikiImageDto(
    val source: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)

/**
 * Fetches publicly licensed Wikipedia / Wikimedia Commons photos and plain-text fighter bios
 * for any fighter in UFC history (UFC 1 through present) as well as UFC organization & staff.
 */
interface WikimediaPhotoApi {
    @GET("w/api.php")
    suspend fun fetchPageImages(
        @Query("titles") titlesPipeSeparated: String,
        @Query("action") action: String = "query",
        @Query("prop") prop: String = "pageimages",
        @Query("piprop") piprop: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 600,
        @Query("pilicense") license: String = "any",
        @Query("redirects") redirects: Int = 1,
        @Query("formatversion") formatVersion: Int = 2,
        @Query("format") format: String = "json",
    ): WikiQueryResponse

    /**
     * Searches English Wikipedia for any UFC / MMA fighter bio from 1993 to present,
     * returning real photos, plain-text introductory bios, and article URLs in ONE request.
     */
    @GET("w/api.php")
    suspend fun searchFighterBios(
        @Query("gsrsearch") searchQuery: String,
        @Query("action") action: String = "query",
        @Query("generator") generator: String = "search",
        @Query("gsrnamespace") namespace: Int = 0,
        @Query("gsrlimit") limit: Int = 15,
        @Query("prop") prop: String = "pageimages|extracts|info",
        @Query("inprop") inprop: String = "url",
        @Query("piprop") piprop: String = "thumbnail",
        @Query("pithumbsize") thumbSize: Int = 500,
        @Query("pilicense") license: String = "any",
        @Query("exintro") exintro: Int = 1,
        @Query("explaintext") explainText: Int = 1,
        @Query("exlimit") exlimit: Int = 15,
        @Query("exchars") exchars: Int = 900,
        @Query("redirects") redirects: Int = 1,
        @Query("formatversion") formatVersion: Int = 2,
        @Query("format") format: String = "json",
    ): WikiQueryResponse

    companion object {
        private const val BASE_URL = "https://en.wikipedia.org/"
        const val USER_AGENT = "UfcItsTimeApp/3.0 (https://github.com/jayairme/Ufc-its-time; Android)"

        fun create(): WikimediaPhotoApi {
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            val uaInterceptor = Interceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(uaInterceptor)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(14, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(WikimediaPhotoApi::class.java)
        }
    }
}
