package com.example.module6.data.repository

import com.example.module6.data.remote.PicsumApi
import com.example.module6.domain.model.Photo
import com.example.module6.domain.repository.PhotoRepository

class PhotoRepositoryImpl(
    private val api: PicsumApi
) : PhotoRepository {

    override suspend fun getPhotos(): List<Photo> {
        return api.getPhotos().map {
            Photo(
                id = it.id,
                author = it.author,
                width = it.width,
                height = it.height,
                url = it.url,
                downloadUrl = it.download_url
            )
        }
    }
}