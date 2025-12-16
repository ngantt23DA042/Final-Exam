package com.example.cakestore.Model

data class OrderDetailModel(
    var orderDetailId: String = "",
    var orderId: String = "",
    var itemId: String = "",
    var price: Double = 0.0,
    var quantity: Int = 0
)
