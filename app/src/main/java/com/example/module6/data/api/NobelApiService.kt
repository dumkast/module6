package com.example.module6.data.api

import com.example.module6.data.remote.NobelPrizeDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header

class NobelApiService(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun getNobelPrizes(
        token: String,
        limit: Int = 25,
        offset: Int = 0,
        year: String? = null,
        category: String? = null
    ): List<NobelPrizeDto> {
        return when {
            year != null && category != null -> {
                try {
                    val prize = client.get("${baseUrl}prizes/${year}/${category}") {
                        header("Authorization", "Bearer $token")
                    }.body<NobelPrizeDto>()
                    listOf(prize)
                } catch (e: Exception) {
                    emptyList()
                }
            }
            else -> {
                try {
                    client.get("${baseUrl}prizes") {
                        header("Authorization", "Bearer $token")
                    }.body()
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }
    }
}