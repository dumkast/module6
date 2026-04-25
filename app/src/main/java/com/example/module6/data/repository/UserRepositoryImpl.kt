package com.example.module6.data.repository

import com.example.module6.data.remote.api.DummyJsonApi
import com.example.module6.domain.model.User
import com.example.module6.domain.repository.UserRepository

class UserRepositoryImpl(
    private val api: DummyJsonApi
) : UserRepository {

    override suspend fun getUsers(token: String): List<User> {
        return api.getUsers(token).users.map { dto ->
            User(
                id = dto.id,
                firstName = dto.firstName,
                lastName = dto.lastName,
                username = dto.username,
                email = dto.email,
                image = dto.image
            )
        }
    }

    override suspend fun getUser(token: String, id: Int): User {
        val dto = api.getUser(token, id)
        return User(
            id = dto.id,
            firstName = dto.firstName,
            lastName = dto.lastName,
            username = dto.username,
            email = dto.email,
            image = dto.image
        )
    }
}