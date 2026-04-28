package com.example.module6.domain.model

data class NobelPrize(
    val id: Int,
    val awardYear: String,
    val category: String,
    val dateAwarded: String?,
    val prizeAmount: Int?,
    val laureates: List<Laureate>
)

data class Laureate(
    val id: String,
    val fullName: String,
    val motivation: String,
    val portion: String
)