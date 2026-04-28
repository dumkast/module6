package com.example.module6.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.data.local.TokenDataStore
import com.example.module6.data.repository.AuthRepositoryImpl
import com.example.module6.data.repository.FavoritesRepositoryImpl
import com.example.module6.data.repository.NobelRepositoryImpl
import com.example.module6.domain.model.NobelPrize
import com.example.module6.domain.usecase.GetNobelPrizesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class NobelUiState {
    object Loading : NobelUiState()
    data class Success(val prizes: List<NobelPrize>) : NobelUiState()
    data class Error(val message: String, val canRetry: Boolean = true) : NobelUiState()
}

class NobelViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val tokenDataStore = TokenDataStore(application)
    private val authRepository = AuthRepositoryImpl(tokenDataStore)
    private val repository = NobelRepositoryImpl { authRepository.getCurrentToken() }
    private val favoritesRepository = FavoritesRepositoryImpl { authRepository.getCurrentToken() }
    private val getNobelPrizesUseCase = GetNobelPrizesUseCase(repository)

    private val _uiState = MutableStateFlow<NobelUiState>(NobelUiState.Loading)
    val uiState: StateFlow<NobelUiState> = _uiState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    init {
        loadPrizesWithDelay()
        loadFavoriteIds()
    }

    private fun loadPrizesWithDelay() {
        viewModelScope.launch {
            delay(500)
            loadPrizes()
        }
    }

    private fun loadFavoriteIds() {
        viewModelScope.launch {
            try {
                val favorites = favoritesRepository.getFavorites()
                _favoriteIds.value = favorites.map { it.id }.toSet()
            } catch (e: Exception) {
                // Игнорируем ошибку загрузки избранного при старте
            }
        }
    }

    fun loadPrizes(year: String? = null, category: String? = null) {
        viewModelScope.launch {
            _uiState.value = NobelUiState.Loading

            try {
                val result = getNobelPrizesUseCase(
                    limit = 200,
                    offset = 0,
                    year = year,
                    category = category
                )

                _uiState.value = when {
                    result.isSuccess -> {
                        val prizes = result.getOrNull() ?: emptyList()
                        if (prizes.isEmpty()) {
                            NobelUiState.Error("Нет данных для выбранных фильтров")
                        } else {
                            NobelUiState.Success(prizes)
                        }
                    }
                    else -> {
                        val error = result.exceptionOrNull()
                        NobelUiState.Error(error?.message ?: "Неизвестная ошибка")
                    }
                }
            } catch (e: Exception) {
                _uiState.value = NobelUiState.Error("Ошибка: ${e.message}")
            }
        }
    }

    fun applyFilters(year: String?, category: String?) {
        loadPrizes(year = year, category = category)
    }

    fun clearFilters() {
        loadPrizes()
    }

    fun addToFavorites(prize: NobelPrize) {
        viewModelScope.launch {
            try {
                favoritesRepository.addToFavorites(prize.id)
                _favoriteIds.value = _favoriteIds.value + prize.id
            } catch (e: Exception) {
                _uiState.value = NobelUiState.Error("Ошибка добавления в избранное: ${e.message}")
            }
        }
    }

    fun removeFromFavorites(prize: NobelPrize) {
        viewModelScope.launch {
            try {
                favoritesRepository.removeFromFavorites(prize.id)
                _favoriteIds.value = _favoriteIds.value - prize.id
            } catch (e: Exception) {
                _uiState.value = NobelUiState.Error("Ошибка удаления из избранного: ${e.message}")
            }
        }
    }

    fun isFavorite(prize: NobelPrize): Boolean {
        return prize.id in _favoriteIds.value
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = NobelUiState.Loading
            try {
                val favorites = favoritesRepository.getFavorites()
                _uiState.value = if (favorites.isNotEmpty()) {
                    NobelUiState.Success(favorites)
                } else {
                    NobelUiState.Error("Нет избранных премий")
                }
            } catch (e: Exception) {
                _uiState.value = NobelUiState.Error("Ошибка загрузки избранного: ${e.message}")
            }
        }
    }
}