package com.example.musicalert.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.data.model.Album
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArtistDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val artistId: Long = checkNotNull(savedStateHandle["artistId"])

    private val repo = ServiceLocator.getRepository(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadAlbums()
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            try {
                val albums = repo.getAlbums(artistId)
                _uiState.value = _uiState.value.copy(loading = false, albums = albums)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message ?: "Erro ao carregar álbuns")
            }
        }
    }

    data class UiState(
        val albums: List<Album> = emptyList(),
        val loading: Boolean = false,
        val error: String? = null
    )
}