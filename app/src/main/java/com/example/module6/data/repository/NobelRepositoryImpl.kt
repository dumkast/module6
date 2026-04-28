package com.example.module6.data.repository

import com.example.module6.data.api.NobelApiService
import com.example.module6.data.remote.KtorClient
import com.example.module6.data.remote.NobelPrizeMapper
import com.example.module6.domain.model.NobelPrize
import com.example.module6.domain.repository.NobelRepository
import java.io.IOException

class NobelRepositoryImpl(
    private val tokenProvider: suspend () -> String?
) : NobelRepository {

    private val apiService = NobelApiService(
        client = KtorClient.client,
        baseUrl = KtorClient.getBaseUrl()
    )

    override suspend fun getNobelPrizes(
        limit: Int,
        offset: Int,
        year: String?,
        category: String?
    ): Result<List<NobelPrize>> {
        return try {
            val token = tokenProvider()

            if (token.isNullOrEmpty()) {
                return Result.failure(Exception("Токен не найден. Пожалуйста, войдите снова."))
            }

            val response = apiService.getNobelPrizes(token, limit, offset, year, category)
            val prizes = NobelPrizeMapper.mapToDomainList(response)

            Result.success(prizes)
        } catch (e: IOException) {
            Result.failure(Exception("Ошибка сети. Проверьте подключение к серверу."))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка загрузки данных: ${e.message}"))
        }
    }
}