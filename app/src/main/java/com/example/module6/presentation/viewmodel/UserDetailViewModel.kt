package com.example.module6.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.data.local.TokenDataStore
import com.example.module6.data.remote.KtorClient
import com.example.module6.data.remote.api.DummyJsonApi
import com.example.module6.data.repository.AuthRepositoryImpl
import com.example.module6.data.repository.UserRepositoryImpl
import com.example.module6.domain.model.User
import com.example.module6.domain.usecase.GetTokenUseCase
import com.example.module6.domain.usecase.GetUserUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UserDetailUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null
)

class UserDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val api = DummyJsonApi(KtorClient.httpClient)
    private val tokenDataStore = TokenDataStore(application)
    private val authRepository = AuthRepositoryImpl(api, tokenDataStore)
    private val userRepository = UserRepositoryImpl(api)
    private val getUserUseCase = GetUserUseCase(userRepository)
    private val getTokenUseCase = GetTokenUseCase(authRepository)

    private val _uiState = MutableStateFlow(UserDetailUiState())
    val uiState: StateFlow<UserDetailUiState> = _uiState

    private var userId: Int = 0

    fun setUserId(id: Int) {
        userId = id
        loadUser()
    }

    fun loadUser() {
        viewModelScope.launch {
            _uiState.value = UserDetailUiState(isLoading = true)

            getTokenUseCase().first()?.let { token ->
                val result = getUserUseCase(token, userId)
                result.onSuccess { user ->
                    _uiState.value = UserDetailUiState(user = user)
                }.onFailure { exception ->
                    _uiState.value = UserDetailUiState(
                        error = exception.message ?: "Неизвестная ошибка"
                    )
                }
            } ?: run {
                _uiState.value = UserDetailUiState(error = "Токен не найден")
            }
        }
    }
}