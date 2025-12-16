package com.example.cakestore.Admin.ViewModel

import androidx.lifecycle.ViewModel
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Admin.Repository.ItemsReponsity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ItemsViewModel : ViewModel() {

    private val repository = ItemsReponsity()
    private val _items = MutableStateFlow<List<ItemsModel>>(emptyList())
    val items: StateFlow<List<ItemsModel>> = _items

    fun fetchItems() {
        repository.getItems { itemList ->
            _items.value = itemList
        }
    }

    fun addNewItem(item: ItemsModel, onComplete: (Boolean) -> Unit) {
        repository.addItem(item) { success ->
            onComplete(success)
            fetchItems()
        }
    }

    fun updateItem(item: ItemsModel, onComplete: (Boolean) -> Unit) {
        repository.updateItem(item) { success ->
            onComplete(success)
            fetchItems()
        }
    }

    fun deleteItem(item: ItemsModel, onComplete: (Boolean) -> Unit) {
        item.itemId?.let { id ->
            repository.deleteItem(id) { success ->
                onComplete(success)
                fetchItems()
            }
        }
    }
}
