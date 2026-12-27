@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.musicalert.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicalert.data.model.Artist
import com.example.musicalert.ui.theme.MusicAlertTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.Alignment

@Composable
fun SearchArtistsScreen(navController: androidx.navigation.NavHostController) {
    val viewModel: SearchViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsState()
    var searchTerm by remember { mutableStateOf("") }

    LaunchedEffect(uiState.error) {
        if (uiState.error != null) {
            snackbarHostState.showSnackbar(uiState.error!!)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            TextField(
                value = searchTerm,
                onValueChange = { searchTerm = it },
                label = { Text(text = "Buscar artista") },
                placeholder = { Text(text = "Digite o nome…") },
                keyboardOptions = KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.search(searchTerm) }),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.search(searchTerm) },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(text = "Buscar")
            }

            if (uiState.loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
            }

            if (uiState.artists.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    uiState.artists.forEach { artist ->
                        ArtistRow(
                            artist = artist,
                            onFollow = { viewModel.follow(artist) },
                            onUnfollow = { viewModel.unfollow(artist) },
                            onClick = { navController.navigate("artist/${artist.artistId}") }
                        )
                    }
                }
            } else if (!uiState.loading && searchTerm.isNotEmpty() && uiState.error == null) {
                Text(text = "Nenhum artista encontrado", modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}

@Composable
fun ArtistRow(
    artist: Artist,
    onFollow: () -> Unit,
    onUnfollow: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        onClick = { onClick() }
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            artist.artworkUrl100?.let { url ->
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp)
                )
            }

            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(text = artist.artistName, style = MaterialTheme.typography.titleMedium)
                artist.primaryGenreName?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (artist.isFollowed) {
                Button(
                    onClick = onUnfollow,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(text = "Seguindo")
                }
            } else {
                Button(
                    onClick = onFollow,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = "Seguir")
                }
            }
        }
    }
}