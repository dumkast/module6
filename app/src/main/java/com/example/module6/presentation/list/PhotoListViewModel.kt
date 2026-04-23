package com.example.module6.presentation.list

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.domain.model.Photo
import com.example.module6.domain.usecase.GetPhotosUseCase
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val photos: List<Photo>) : UiState()
    data class Error(val message: String) : UiState()
}

class PhotoListViewModel(
    private val getPhotosUseCase: GetPhotosUseCase
) : ViewModel() {

    var state by mutableStateOf<UiState>(UiState.Loading)
        private set

    init {
        loadPhotos()
    }

    fun loadPhotos() {
        viewModelScope.launch {
            state = UiState.Loading
            try {
                state = UiState.Success(getPhotosUseCase())
            } catch (e: Exception) {
                state = UiState.Error(e.message ?: "Error")
            }
        }
    }
}