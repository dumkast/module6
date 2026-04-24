package com.example.module6.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.module6.domain.usecase.GetNobelPrizesUseCase

class NobelViewModelFactory(
    private val getNobelPrizesUseCase: GetNobelPrizesUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NobelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NobelViewModel(getNobelPrizesUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}