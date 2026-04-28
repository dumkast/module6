package com.example.module6.data.repository

import com.example.module6.data.api.AuthApiService
import com.example.module6.data.local.TokenDataStore
import com.example.module6.data.remote.KtorClient
import com.example.module6.domain.model.User
import com.example.module6.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthRepositoryImpl(
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    private val apiService = AuthApiService(
        client = KtorClient.client,
        baseUrl = KtorClient.getBaseUrl()
    )

    override suspend fun login(username: String, password: String): User {
        val response = apiService.login(username, password)
        tokenDataStore.saveToken(response.token)

        val userDto = apiService.getCurrentUser(response.token)
        return User(
            id = userDto.id,
            username = userDto.username,
            role = userDto.role
        )
    }

    override fun getToken(): Flow<String?> = tokenDataStore.token

    override suspend fun logout() {
        tokenDataStore.clearToken()
    }

    suspend fun getCurrentToken(): String? {
        return try {
            tokenDataStore.token.first()
        } catch (e: Exception) {
            null
        }
    }
}