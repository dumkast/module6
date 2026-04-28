package com.example.module6.data.remote

import com.example.module6.domain.model.Laureate
import com.example.module6.domain.model.NobelPrize

object NobelPrizeMapper {

    fun mapToDomain(dto: NobelPrizeDto): NobelPrize {
        return NobelPrize(
            id = dto.id,
            awardYear = dto.year,
            category = dto.category,
            dateAwarded = dto.dateAwarded,
            prizeAmount = dto.prizeAmount.toInt(),
            laureates = dto.laureates?.map { mapLaureateToDomain(it) } ?: emptyList()
        )
    }

    fun mapLaureateToDomain(dto: LaureateDto): Laureate {
        return Laureate(
            id = dto.id,
            fullName = dto.fullName,
            motivation = dto.motivation,
            portion = dto.share
        )
    }

    fun mapToDomainList(dtos: List<NobelPrizeDto>): List<NobelPrize> {
        return dtos.map { mapToDomain(it) }
    }
}