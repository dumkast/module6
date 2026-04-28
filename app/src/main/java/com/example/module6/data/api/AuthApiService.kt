package com.example.module6.data.api

import com.example.module6.data.remote.dto.LoginRequest
import com.example.module6.data.remote.dto.LoginResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApiService(
    private val client: HttpClient,
    private val baseUrl: String
) {
    suspend fun login(username: String, password: String): LoginResponse {
        return client.post("${baseUrl}auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(username, password))
        }.body()
    }

    suspend fun getCurrentUser(token: String): UserDto {
        return client.get("${baseUrl}users/me") {
            header("Authorization", "Bearer $token")
        }.body()
    }
}

@kotlinx.serialization.Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val role: String
)