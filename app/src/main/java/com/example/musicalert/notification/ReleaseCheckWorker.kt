package com.example.musicalert.notification

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.musicalert.data.local.AppDatabase
import com.example.musicalert.data.remote.ItunesApiClient
import com.example.musicalert.data.repository.ArtistRepository
import kotlinx.coroutines.runBlocking

class ReleaseCheckWorker(context: Context, params: WorkerParameters) :
    Worker(context, params) {

    override fun doWork(): Result {
        return runBlocking {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val repo = ArtistRepository(ItunesApiClient.getInstance(), db)
                val followed = daoFollowed(db)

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

    private fun daoFollowed(db: AppDatabase): List<com.example.musicalert.data.local.ArtistEntity> {
        // Coleta síncrona simples para o Worker
        var result: List<com.example.musicalert.data.local.ArtistEntity> = emptyList()
        val latch = java.util.concurrent.CountDownLatch(1)
        kotlinx.coroutines.GlobalScope.launch {
            result = db.artistDao().getAllFollowed().first()
            latch.countDown()
        }
        latch.await()
        return result
    }
}