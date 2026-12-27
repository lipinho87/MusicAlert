package com.example.musicalert.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.data.model.Artist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val context: android.content.Context) : ViewModel() {

    private val repo = ServiceLocator.getRepository(context)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun search(term: String) {
        viewModelScope.launch {
            _uiState = _uiState.copy(loading = true, error = null)
            try {
                val artists = repo.searchArtists(term)
                _uiState = _uiState.copy(loading = false, artists = artists)
            } catch (e: Exception) {
                _uiState = _uiState.copy(loading = false, error = e.message ?: "Erro ao buscar")
            }
        }
    }

    fun follow(artist: Artist) {
        viewModelScope.launch {
            repo.followArtist(artist)
            // Atualiza a lista local marcando como seguido
            val current = _uiState.value
            val updated = current.artists.map { a ->
                if (a.artistId == artist.artistId) a.copy(isFollowed = true) else a
            }
            _uiState = current.copy(artists = updated)
        }
    }

    fun unfollow(artist: Artist) {
        viewModelScope.launch {
            repo.unfollowArtist(artist.artistId)
            val current = _uiState.value
            val updated = current.artists.map { a ->
                if (a.artistId == artist.artistId) a.copy(isFollowed = false) else a
            }
            _uiState = current.copy(artists = updated)
        }
    }

    data class UiState(
        val artists: List<Artist> = emptyList(),
        val loading: Boolean = false,
        val error: String? = null
    )
}