package com.example.musicalert.data.repository

import com.example.musicalert.data.local.AppDatabase
import com.example.musicalert.data.local.ArtistEntity
import com.example.musicalert.data.model.Artist
import com.example.musicalert.data.model.Album
import com.example.musicalert.data.remote.ItunesApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ArtistRepository(
    private val api: ItunesApiClient,
    private val db: AppDatabase
) {
    private val dao = db.artistDao()

    suspend fun searchArtists(term: String): List<Artist> =
        api.searchArtists(term).results

    suspend fun getAlbums(artistId: Long): List<Album> =
        api.searchAlbums(artistId).results

    suspend fun followArtist(artist: Artist) {
        dao.insert(ArtistEntity(
            artistId = artist.artistId,
            artistName = artist.artistName,
            artworkUrl100 = artist.artworkUrl100,
            primaryGenreName = artist.primaryGenreName
        ))
    }

    suspend fun unfollowArtist(artistId: Long) {
        dao.deleteById(artistId)
    }

    fun getFollowedArtists(): Flow<List<ArtistEntity>> = dao.getAllFollowed()

    suspend fun isFollowed(artistId: Long): Boolean = dao.countFollowed(artistId) > 0

    suspend fun getFollowedArtistEntities(): List<ArtistEntity> {
        // Flow não é suspend; usamos uma coleta única
        return run {
            var result: List<ArtistEntity> = emptyList()
            val job = kotlinx.coroutines.launch {
                result = dao.getAllFollowed().first()
            }
            job.join()
            result
        }
    }
}