package com.example.module6.data.repository

import com.example.module6.data.api.FavoritesApiService
import com.example.module6.data.remote.KtorClient
import com.example.module6.data.remote.NobelPrizeMapper
import com.example.module6.domain.model.NobelPrize

class FavoritesRepositoryImpl(
    private val tokenProvider: suspend () -> String?
) {
    private val apiService = FavoritesApiService(
        client = KtorClient.client,
        baseUrl = KtorClient.getBaseUrl()
    )

    suspend fun getFavorites(): List<NobelPrize> {
        val token = tokenProvider() ?: throw Exception("Токен не найден")
        val response = apiService.getFavorites(token)
        return NobelPrizeMapper.mapToDomainList(response)
    }

    suspend fun addToFavorites(prizeId: Int) {
        val token = tokenProvider() ?: throw Exception("Токен не найден")
        apiService.addToFavorites(token, prizeId)
    }

    suspend fun removeFromFavorites(prizeId: Int) {
        val token = tokenProvider() ?: throw Exception("Токен не найден")
        apiService.removeFromFavorites(token, prizeId)
    }
}