package com.example.module6.domain.repository

import com.example.module6.domain.model.Photo

interface PhotoRepository {
    suspend fun getPhotos(): List<Photo>
}