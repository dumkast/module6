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
import com.example.module6.domain.usecase.GetUsersUseCase
import com.example.module6.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UsersListUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null,
    val isLoggedOut: Boolean = false
)

class UsersListViewModel(application: Application) : AndroidViewModel(application) {

    private val api = DummyJsonApi(KtorClient.httpClient)
    private val tokenDataStore = TokenDataStore(application)
    private val authRepository = AuthRepositoryImpl(api, tokenDataStore)
    private val userRepository = UserRepositoryImpl(api)
    private val getUsersUseCase = GetUsersUseCase(userRepository)
    private val getTokenUseCase = GetTokenUseCase(authRepository)
    private val logoutUseCase = LogoutUseCase(authRepository)

    private val _uiState = MutableStateFlow(UsersListUiState())
    val uiState: StateFlow<UsersListUiState> = _uiState

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UsersListUiState(isLoading = true)

            getTokenUseCase().first()?.let { token ->
                val result = getUsersUseCase(token)
                result.onSuccess { users ->
                    _uiState.value = UsersListUiState(users = users)
                }.onFailure { exception ->
                    _uiState.value = UsersListUiState(
                        error = exception.message ?: "Неизвестная ошибка"
                    )
                }
            } ?: run {
                _uiState.value = UsersListUiState(error = "Токен не найден")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.value = UsersListUiState(isLoggedOut = true)
        }
    }
}