package com.example.musicalert.data.remote

import com.example.musicalert.data.model.Album
import com.example.musicalert.data.model.ItunesArtistResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request

const val ITUNES_BASE_URL = "https://itunes.apple.com"

class ItunesApiClient private constructor(private val client: OkHttpClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun searchArtists(term: String, limit: Int = 20): ItunesArtistResponse = withContext(Dispatchers.IO) {
        val url = "$ITUNES_BASE_URL/search?term=${java.net.URLEncoder.encode(term, "UTF-8")}" +
            "&entity=musicArtist&limit=$limit"
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) throw RuntimeException("Erro ${response.code} ao buscar artistas")
        val body = response.body?.string() ?: throw RuntimeException("Resposta vazia")
        json.decodeFromString<ItunesArtistResponse>(body)
    }

    // O "lookup" devolve primeiro o artista e só depois os álbuns, sem ordem de data garantida.
    suspend fun lookupAlbums(artistId: Long): List<Album> = withContext(Dispatchers.IO) {
        val url = "$ITUNES_BASE_URL/lookup?id=$artistId&entity=album&limit=200&sort=recent"
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw RuntimeException("Erro ${response.code} ao buscar álbuns")
            val body = response.body?.string() ?: throw RuntimeException("Resposta vazia")
            json.parseToJsonElement(body).jsonObject.getValue("results").jsonArray
                .filter { it.jsonObject["wrapperType"]?.jsonPrimitive?.content == "collection" }
                .map { json.decodeFromJsonElement<Album>(it) }
                .sortedByDescending { it.releaseDate.orEmpty() }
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