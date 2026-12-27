package com.example.musicalert.notification

import android.content.Context
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.musicalert.di.ServiceLocator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class ReleaseCheckWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Sem permissão não se marca nada como avisado, para avisar mais tarde.
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            return Result.success()
        }

        val repo = ServiceLocator.getRepository(applicationContext)
        val prefs = applicationContext.getSharedPreferences("releases", Context.MODE_PRIVATE)
        val today = day(System.currentTimeMillis())
        var failed = false

        for (artist in repo.getFollowedArtists().first()) {
            try {
                val key = artist.artistId.toString()
                val notified = prefs.getStringSet(key, emptySet()).orEmpty().toMutableSet()
                val followedDay = day(artist.followedAt)

                // Só lançamentos desde que o artista é seguido, já disponíveis e ainda não avisados.
                val new = repo.getAlbums(artist.artistId).filter {
                    val released = it.releaseDate?.take(10) ?: return@filter false
                    released >= followedDay && released <= today &&
                        it.collectionId.toString() !in notified
                }

                for (album in new) {
                    NotificationHelper.notifyNewRelease(
                        applicationContext,
                        album.collectionId.hashCode(),
                        artist.artistName,
                        album.collectionName,
                        album.releaseDate?.take(10)
                    )
                    notified.add(album.collectionId.toString())
                }
                prefs.edit().putStringSet(key, notified).apply()
            } catch (e: Exception) {
                failed = true
            }
        }
        return if (failed) Result.retry() else Result.success()
    }

    private fun day(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(millis))

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReleaseCheckWorker>(12, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "release_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
