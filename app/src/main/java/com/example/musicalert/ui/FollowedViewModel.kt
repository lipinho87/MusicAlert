package com.example.musicalert.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.data.local.ArtistEntity
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FollowedViewModel(private val context: android.content.Context) : ViewModel() {

    private val repo = ServiceLocator.getRepository(context)

    val uiState: StateFlow<List<ArtistEntity>> =
        repo.getFollowedArtists().stateIn(
            scope = viewModelScope,
            started = androidx.lifecycle.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun unfollow(artistId: Long) {
        viewModelScope.launch {
            repo.unfollowArtist(artistId)
        }
    }
}