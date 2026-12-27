package com.example.musicalert.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicalert.di.ServiceLocator
import com.example.musicalert.data.model.Album
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArtistDetailViewModel(
    private val context: android.content.Context,
    private val artistId: Long
) : ViewModel() {

    private val repo = ServiceLocator.getRepository(context)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        loadAlbums()
    }

    fun loadAlbums() {
        viewModelScope.launch {
            _uiState = _uiState.copy(loading = true, error = null)
            try {
                val albums = repo.getAlbums(artistId)
                _uiState = _uiState.copy(loading = false, albums = albums)
            } catch (e: Exception) {
                _uiState = _uiState.copy(loading = false, error = e.message ?: "Erro ao carregar álbuns")
            }
        }
    }

    data class UiState(
        val albums: List<Album> = emptyList(),
        val loading: Boolean = false,
        val error: String? = null
    )
}