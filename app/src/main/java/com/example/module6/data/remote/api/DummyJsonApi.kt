package com.example.module6.data.remote.api

import com.example.module6.data.remote.dto.LoginRequest
import com.example.module6.data.remote.dto.LoginResponse
import com.example.module6.data.remote.dto.UserDto
import com.example.module6.data.remote.dto.UsersResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class DummyJsonApi(private val client: HttpClient) {

    suspend fun login(username: String, password: String): LoginResponse {
        return client.post("https://dummyjson.com/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(username, password))
        }.body()
    }

    suspend fun getUsers(token: String): UsersResponse {
        return client.get("https://dummyjson.com/users") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun getUser(token: String, id: Int): UserDto {
        return client.get("https://dummyjson.com/users/$id") {
            header("Authorization", "Bearer $token")
        }.body()
    }
}