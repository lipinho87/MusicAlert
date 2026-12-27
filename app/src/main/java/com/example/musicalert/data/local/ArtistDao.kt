package com.example.musicalert.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(artist: ArtistEntity)

    @Delete
    suspend fun delete(artist: ArtistEntity)

    @Query("SELECT * FROM followed_artists ORDER BY followedAt DESC")
    fun getAllFollowed(): Flow<List<ArtistEntity>>

    @Query("SELECT * FROM followed_artists WHERE artistId = :id")
    suspend fun isFollowed(id: Long): Boolean

    @Query("SELECT COUNT(*) FROM followed_artists WHERE artistId = :id")
    suspend fun countFollowed(id: Long): Int

    @Query("DELETE FROM followed_artists WHERE artistId = :id")
    suspend fun deleteById(id: Long)
}