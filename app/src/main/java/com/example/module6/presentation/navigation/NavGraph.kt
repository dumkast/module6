package com.example.module6.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.module6.domain.model.Photo
import com.example.module6.presentation.detail.PhotoDetailScreen
import com.example.module6.presentation.list.PhotoListScreen
import com.example.module6.presentation.list.PhotoListViewModel

@Composable
fun NavGraph(viewModel: PhotoListViewModel) {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "list") {
        composable("list") {
            PhotoListScreen(viewModel) { photo ->
                navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("photo", photo)
                navController.navigate("detail")
            }
        }

        composable("detail") {
            val photo =
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.get<Photo>("photo")

            photo?.let {
                PhotoDetailScreen(it)
            }
        }
    }
}