package com.example.module6.domain.usecase

import com.example.module6.domain.model.User
import com.example.module6.domain.repository.UserRepository

class GetUserUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(token: String, id: Int): Result<User> {
        return try {
            val user = userRepository.getUser(token, id)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}