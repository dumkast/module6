package com.example.module6.domain.usecase

import com.example.module6.domain.model.User
import com.example.module6.domain.repository.AuthRepository

class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<User> {
        return try {
            val user = authRepository.login(username, password)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}