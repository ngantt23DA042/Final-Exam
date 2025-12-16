package com.example.cakestore.Admin.ViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cakestore.Admin.Repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AdminStats(
    val totalProducts: Int = 0,
    val totalUsers: Int = 0,
    val totalOrders: Int = 0,
    val totalCategories: Int = 0,
    val totalRatings: Int = 0
)

class AdminViewModel(private val repository: AdminRepository = AdminRepository()) : ViewModel() {

    private val _stats = MutableStateFlow(AdminStats())
    val stats: StateFlow<AdminStats> = _stats

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val products = repository.getTotalProducts()
            val users = repository.getTotalUsers()
            val orders = repository.getTotalOrders()
            val categories = repository.getTotalCategories()
            val ratings = repository.getTotalRatings()

            _stats.value = AdminStats(
                totalProducts = products,
                totalUsers = users,
                totalOrders = orders,
                totalCategories = categories,
                totalRatings = ratings
            )
        }
    }
}
