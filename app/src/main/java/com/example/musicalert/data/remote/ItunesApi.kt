package com.example.musicalert.data.remote

import com.example.musicalert.data.model.ItunesAlbumResponse
import com.example.musicalert.data.model.ItunesArtistResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

const val ITUNES_BASE_URL = "https://itunes.apple.com"

class ItunesApiClient private constructor(private val client: OkHttpClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun searchArtists(term: String, limit: Int = 20): ItunesArtistResponse {
        val url = "$ITUNES_BASE_URL/search?term=${java.net.URLEncoder.encode(term, "UTF-8")}" +
            "&entity=musicArtist&limit=$limit"
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) throw RuntimeException("Erro ${response.code} ao buscar artistas")
        val body = response.body?.string() ?: throw RuntimeException("Resposta vazia")
        return withContext(Dispatchers.Default) {
            json.decodeFromString<ItunesArtistResponse>(body)
        }
    }

    suspend fun searchAlbums(artistId: Long, limit: Int = 10): ItunesAlbumResponse {
        val url = "$ITUNES_BASE_URL/search?entity=album&attribute=artistTerm&id=$artistId" +
            "&limit=$limit&sort=recent"
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) throw RuntimeException("Erro ${response.code} ao buscar álbuns")
        val body = response.body?.string() ?: throw RuntimeException("Resposta vazia")
        return withContext(Dispatchers.Default) {
            json.decodeFromString<ItunesAlbumResponse>(body)
        }
    }

    companion object {
        @Volatile private var INSTANCE: ItunesApiClient? = null

        fun getInstance(): ItunesApiClient {
            return INSTANCE ?: synchronized(this) {
                ItunesApiClient(OkHttpClient.Builder()
                    .connectTimeout(15_000, java.util.concurrent.TimeUnit.MILLISECONDS)
                    .readTimeout(15_000, java.util.concurrent.TimeUnit.MILLISECONDS)
                    .build())
                .also { INSTANCE = it }
            }
        }
    }
}