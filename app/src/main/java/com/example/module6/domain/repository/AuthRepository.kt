package com.example.module6.domain.repository

import com.example.module6.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(username: String, password: String): User
    fun getToken(): Flow<String?>
    suspend fun logout()
}