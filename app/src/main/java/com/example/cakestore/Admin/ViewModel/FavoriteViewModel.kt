package com.example.cakestore.Admin.ViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.cakestore.Admin.Repository.FavoriteRepository
import com.example.cakestore.Model.FavoriteModel

class FavoriteViewModel : ViewModel() {
    private val repository = FavoriteRepository()

    val allFavorites = mutableStateOf(listOf<FavoriteModel>())

    fun loadAllFavorites() {
        repository.getAllFavorites { result ->
            allFavorites.value = result
        }
    }
}
