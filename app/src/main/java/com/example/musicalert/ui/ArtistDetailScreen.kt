@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.musicalert.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicalert.data.model.Album
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize

@Composable
fun ArtistDetailScreen(artistId: Long, navController: androidx.navigation.NavHostController) {
    val viewModel: ArtistDetailViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text(text = "Lançamentos") },
                colors = androidx.compose.material3.TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            if (uiState.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
            }

            if (uiState.error != null) {
                Text(text = uiState.error!!, modifier = Modifier.padding(top = 24.dp))
            }

            if (uiState.albums.isNotEmpty()) {
                Text(text = "Álbuns mais recentes", modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                uiState.albums.forEach { album ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text(text = album.collectionName) },
                            supportingContent = {
                                Column {
                                    Text(text = "${album.collectionType} · ${album.primaryGenreName ?: ""}")
                                    album.releaseDate?.let {
                                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        )
                    }
                }
            } else if (!uiState.loading && uiState.error == null) {
                Text(text = "Nenhum lançamento encontrado.", modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}