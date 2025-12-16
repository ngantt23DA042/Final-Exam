package com.example.cakestore.Admin.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cakestore.Admin.Repository.OrderDetailRepository
import com.example.cakestore.Model.OrderDetailModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel : ViewModel() {
    private val repository = OrderDetailRepository()

    private val _orderDetail = MutableStateFlow<List<OrderDetailModel>>(emptyList())
    val orderDetail: StateFlow<List<OrderDetailModel>> = _orderDetail

    fun fetchOrderDetail() {
        viewModelScope.launch {
            _orderDetail.value = repository.getOrderDetail()
        }
    }
}