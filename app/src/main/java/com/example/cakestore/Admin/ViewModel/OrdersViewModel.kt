package com.example.cakestore.Admin.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cakestore.Admin.Repository.OrdersRepository
import com.example.cakestore.Model.OrderModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrdersViewModel : ViewModel() {
    private val repository = OrdersRepository()

    private val _orders = MutableStateFlow<List<OrderModel>>(emptyList())
    val orders: StateFlow<List<OrderModel>> = _orders

    fun fetchOrders() {
        viewModelScope.launch {
            _orders.value = repository.getOrders()
        }
    }

    fun deleteOrder(orderId: String, onComplete: (Boolean) -> Unit) {
        repository.deleteOrder(orderId) {
            if (it) fetchOrders()
            onComplete(it)
        }
    }

    fun updateOrderStatus(orderId: String, status: String, onComplete: (Boolean) -> Unit) {
        repository.updateOrderStatus(orderId, status) {
            if (it) fetchOrders()
            onComplete(it)
        }
    }
}
