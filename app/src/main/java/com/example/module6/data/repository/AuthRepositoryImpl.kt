package com.example.module6.data.repository

import com.example.module6.data.local.TokenDataStore
import com.example.module6.data.remote.api.DummyJsonApi
import com.example.module6.domain.model.User
import com.example.module6.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val api: DummyJsonApi,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override suspend fun login(username: String, password: String): User {
        val response = api.login(username, password)
        tokenDataStore.saveToken(response.accessToken)
        return User(
            id = response.id,
            firstName = response.firstName,
            lastName = response.lastName,
            username = response.username,
            email = response.email,
            image = response.image
        )
    }

    override fun getToken(): Flow<String?> = tokenDataStore.token

    override suspend fun logout() {
        tokenDataStore.clearToken()
    }
}