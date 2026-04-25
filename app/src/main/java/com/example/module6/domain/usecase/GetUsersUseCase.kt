package com.example.module6.domain.usecase

import com.example.module6.domain.model.User
import com.example.module6.domain.repository.UserRepository

class GetUsersUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(token: String): Result<List<User>> {
        return try {
            val users = userRepository.getUsers(token)
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}