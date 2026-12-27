package com.example.musicalert.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.musicalert.data.local.AppDatabase
import com.example.musicalert.data.remote.ItunesApiClient
import com.example.musicalert.data.repository.ArtistRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class ReleaseCheckWorker(context: Context, params: WorkerParameters) :
    Worker(context, params) {

    override fun doWork(): Result {
        return runBlocking {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val repo = ArtistRepository(ItunesApiClient.getInstance(), db)
                val followed = db.artistDao().getAllFollowed().first()

                for (entity in followed) {
                    val albums = repo.getAlbums(entity.artistId)
                    // Pega o álbum mais recente
                    val latest = albums.firstOrNull()
                    if (latest != null) {
                        NotificationHelper.notifyNewRelease(
                            applicationContext,
                            entity.artistName,
                            latest.collectionName,
                            latest.releaseDate
                        )
                    }
                }
                Result.success()
            } catch (e: Exception) {
                Result.failure()
            }
        }
    }
}
