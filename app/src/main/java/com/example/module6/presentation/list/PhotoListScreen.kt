package com.example.module6.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.module6.domain.model.Photo

@Composable
fun PhotoListScreen(
    viewModel: PhotoListViewModel,
    onPhotoClick: (Photo) -> Unit
) {
    when (val state = viewModel.state) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

        is UiState.Error -> Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            Button(onClick = { viewModel.loadPhotos() }) { Text("Повторить") }
        }

        is UiState.Success -> Column(Modifier.fillMaxSize()) {
            Text(
                text = "Photos",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp).statusBarsPadding()
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.photos) { photo ->
                    Card(
                        onClick = { onPhotoClick(photo) },
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE0E0E0)
                        )
                    ) {
                        Column {
                            AsyncImage(
                                model = photo.downloadUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                            Text(
                                text = photo.author,
                                modifier = Modifier.padding(8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}