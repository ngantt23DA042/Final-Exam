package com.example.cakestore.Model

data class OrderModel(
    var orderId: String = "",
    var orderDate: String = "",
    var status: String = "",
    var totalPrice: Double = 0.0,
    var userId: String = "",
    var paymentMethod: String =""
)
