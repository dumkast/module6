package com.example.module6.domain.usecase

import com.example.module6.domain.repository.PhotoRepository

class GetPhotosUseCase(
    private val repository: PhotoRepository
) {
    suspend operator fun invoke() = repository.getPhotos()
}