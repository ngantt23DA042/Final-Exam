package com.example.cakestore.Admin.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cakestore.Model.RatingModel
import com.example.cakestore.Admin.Repository.RatingRepository
import com.example.cakestore.Model.ItemsModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RatingViewModel : ViewModel() {

    private val repository = RatingRepository()

    private val _ratings = MutableStateFlow<List<RatingModel>>(emptyList())
    val ratings: StateFlow<List<RatingModel>> = _ratings

    private val _items = MutableStateFlow<List<ItemsModel>>(emptyList())
    val items: StateFlow<List<ItemsModel>> = _items

    init {
        fetchItems()
        fetchRatings()
    }

    private fun fetchItems() {
        viewModelScope.launch {
            _items.value = repository.getItems()
        }
    }

    fun fetchRatings() {
        viewModelScope.launch {
            _ratings.value = repository.getRatings()
        }
    }

    fun getItemById(itemId: String): ItemsModel? {
        return _items.value.find { it.itemId == itemId }
    }

}
