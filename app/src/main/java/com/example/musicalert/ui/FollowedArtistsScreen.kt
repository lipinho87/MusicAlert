@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.musicalert.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicalert.data.local.ArtistEntity
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.clickable

@Composable
fun FollowedArtistsScreen(navController: androidx.navigation.NavHostController) {
    val viewModel: FollowedViewModel = viewModel()
    val followed by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text(text = "Artistas Seguidos") },
                colors = androidx.compose.material3.TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            if (followed.isEmpty()) {
                Text(text = "Você ainda não segue nenhum artista.", modifier = Modifier.padding(top = 24.dp))
            } else {
                followed.forEach { entity ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        ListItem(
                            modifier = Modifier.clickable { navController.navigate("artist/${entity.artistId}") },
                            headlineContent = {
                                Text(text = entity.artistName, style = MaterialTheme.typography.titleMedium)
                                entity.primaryGenreName?.let {
                                    Text(text = it, style = MaterialTheme.typography.bodySmall)
                                }
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Artista"
                                )
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = { viewModel.unfollow(entity.artistId) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Deixar de seguir"
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}