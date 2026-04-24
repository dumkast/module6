package com.example.module6.domain.repository

import com.example.module6.domain.model.NobelPrize

interface NobelRepository {

    suspend fun getNobelPrizes(
        limit: Int = 25,
        offset: Int = 0,
        year: String? = null,
        category: String? = null
    ): Result<List<NobelPrize>>
}