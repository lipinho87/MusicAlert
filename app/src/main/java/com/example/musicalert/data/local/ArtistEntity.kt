package com.example.musicalert.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "followed_artists")
data class ArtistEntity(
    @PrimaryKey val artistId: Long,
    val artistName: String,
    val artworkUrl100: String?,
    val primaryGenreName: String?,
    val followedAt: Long = System.currentTimeMillis()
)