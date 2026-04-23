package com.example.module6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.example.module6.data.remote.PicsumApi
import com.example.module6.data.repository.PhotoRepositoryImpl
import com.example.module6.domain.usecase.GetPhotosUseCase
import com.example.module6.presentation.list.PhotoListViewModel
import com.example.module6.presentation.navigation.NavGraph
import com.example.module6.ui.theme.Module6Theme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://picsum.photos/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(PicsumApi::class.java)
        val repository = PhotoRepositoryImpl(api)
        val useCase = GetPhotosUseCase(repository)

        setContent {
            Module6Theme {
                val viewModel = remember {
                    PhotoListViewModel(useCase)
                }
                NavGraph(viewModel)
            }
        }
    }
}