package com.example.module6.domain.repository

import com.example.module6.domain.model.User

interface UserRepository {
    suspend fun getUsers(token: String): List<User>
    suspend fun getUser(token: String, id: Int): User
}