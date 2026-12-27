package com.example.musicalert.di

import android.content.Context
import com.example.musicalert.data.local.AppDatabase
import com.example.musicalert.data.remote.ItunesApiClient
import com.example.musicalert.data.repository.ArtistRepository

object ServiceLocator {
    @Volatile private var repository: ArtistRepository? = null

    fun getRepository(context: Context): ArtistRepository {
        return repository ?: synchronized(this) {
            val db = AppDatabase.getDatabase(context.applicationContext)
            ArtistRepository(ItunesApiClient.getInstance(), db)
                .also { repository = it }
        }
    }
}