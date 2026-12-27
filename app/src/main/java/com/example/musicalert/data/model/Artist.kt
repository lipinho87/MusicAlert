package com.example.musicalert.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Artist(
    @SerialName("artistId") val artistId: Long,
    @SerialName("artistName") val artistName: String,
    @SerialName("artistViewUrl") val artistViewUrl: String? = null,
    @SerialName("artworkUrl100") val artworkUrl100: String? = null,
    @SerialName("primaryGenreName") val primaryGenreName: String? = null,
    @SerialName("isFollowed") val isFollowed: Boolean = false
) {
    val imageUrl: String? get() = artworkUrl100
}

@Serializable
data class Album(
    @SerialName("collectionId") val collectionId: Long,
    @SerialName("artistId") val artistId: Long,
    @SerialName("collectionName") val collectionName: String,
    @SerialName("collectionType") val collectionType: String,
    @SerialName("releaseDate") val releaseDate: String? = null,
    @SerialName("artworkUrl100") val artworkUrl100: String? = null,
    @SerialName("primaryGenreName") val primaryGenreName: String? = null
) {
    val isAlbum: Boolean get() = collectionType.equals("album", ignoreCase = true)
}

@Serializable
data class ItunesArtistResponse(
    val resultCount: Int,
    val results: List<Artist>
)

@Serializable
data class ItunesAlbumResponse(
    val resultCount: Int,
    val results: List<Album>
)