package com.example.musicalert.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.data.local.ArtistEntity
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FollowedViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = ServiceLocator.getRepository(application)

    val uiState: StateFlow<List<ArtistEntity>> =
        repo.getFollowedArtists().stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun unfollow(artistId: Long) {
        viewModelScope.launch {
            repo.unfollowArtist(artistId)
        }
    }
}