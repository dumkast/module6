package com.example.module6.domain.usecase

import com.example.module6.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class GetTokenUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): Flow<String?> = authRepository.getToken()
}