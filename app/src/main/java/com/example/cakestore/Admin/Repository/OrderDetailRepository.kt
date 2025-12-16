package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.OrderDetailModel
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class OrderDetailRepository {
    private val dbRef = FirebaseDatabase.getInstance().getReference("OrderDetail")

    suspend fun getOrderDetail(): List<OrderDetailModel> {
        return try {
            val snapshot = dbRef.get().await()
            snapshot.children.mapNotNull { it.getValue(OrderDetailModel::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}