package com.example.module6.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class NobelPrizeDto(
    val id: Int,
    val year: String,
    val category: String,
    val prizeAmount: Long,
    val dateAwarded: String,
    val laureates: List<LaureateDto>? = null
)

@Serializable
data class LaureateDto(
    val id: String,
    val fullName: String,
    val share: String,
    val motivation: String
)