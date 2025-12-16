package com.example.cakestore.Admin.ViewModel

import androidx.lifecycle.ViewModel
import com.example.cakestore.Admin.Repository.CategoriesRepository
import com.example.cakestore.Model.CategoryModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CategoriesViewModel : ViewModel() {

    private val repository = CategoriesRepository()
    private val _categories = MutableStateFlow<List<CategoryModel>>(emptyList())
    val categories: StateFlow<List<CategoryModel>> = _categories

    fun fetchCategories() {
        repository.getCategories {
            _categories.value = it
        }
    }

    fun addCategory(category: CategoryModel, onComplete: (Boolean) -> Unit) {
        repository.addCategory(category) {
            onComplete(it)
            fetchCategories()
        }
    }

    fun updateCategory(category: CategoryModel, onComplete: (Boolean) -> Unit) {
        repository.updateCategory(category) {
            onComplete(it)
            fetchCategories()
        }
    }

    fun deleteCategory(categoryId: Int, onComplete: (Boolean) -> Unit) {
        repository.deleteCategory(categoryId) {
            onComplete(it)
            fetchCategories()
        }
    }
}
