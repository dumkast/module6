package com.example.module6.data.api

import com.example.module6.data.remote.NobelPrizeDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post

class FavoritesApiService(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun getFavorites(token: String): List<NobelPrizeDto> {
        return try {
            client.get("${baseUrl}users/me/prizes") {
                header("Authorization", "Bearer $token")
            }.body()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addToFavorites(token: String, prizeId: Int) {
        try {
            client.post("${baseUrl}users/me/prizes/$prizeId") {
                header("Authorization", "Bearer $token")
            }
        } catch (e: Exception) {
            throw Exception("Ошибка добавления в избранное: ${e.message}")
        }
    }

    suspend fun removeFromFavorites(token: String, prizeId: Int) {
        try {
            client.delete("${baseUrl}users/me/prizes/$prizeId") {
                header("Authorization", "Bearer $token")
            }
        } catch (e: Exception) {
            throw Exception("Ошибка удаления из избранного: ${e.message}")
        }
    }
}