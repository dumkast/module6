package com.example.module6.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.module6.data.local.TokenDataStore
import com.example.module6.data.remote.KtorClient
import com.example.module6.data.remote.api.DummyJsonApi
import com.example.module6.data.repository.AuthRepositoryImpl
import com.example.module6.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val api = DummyJsonApi(KtorClient.httpClient)
    private val tokenDataStore = TokenDataStore(application)
    private val authRepository = AuthRepositoryImpl(api, tokenDataStore)
    private val loginUseCase = LoginUseCase(authRepository)

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)

            val result = loginUseCase(username, password)

            result.onSuccess {
                _uiState.value = LoginUiState(isSuccess = true)
            }.onFailure { exception ->
                _uiState.value = LoginUiState(
                    error = when {
                        exception.message?.contains("Unable to resolve host") == true ->
                            "Нет соединения с интернетом"
                        exception.message?.contains("401") == true ->
                            "Неверные данные"
                        else -> "Ошибка: ${exception.message}"
                    }
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = LoginUiState()
    }
}