package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.OrderModel
import com.google.firebase.database.*
import kotlinx.coroutines.tasks.await

class OrdersRepository {
    private val dbRef = FirebaseDatabase.getInstance().getReference("Order")

    suspend fun getOrders(): List<OrderModel> {
        return try {
            val snapshot = dbRef.get().await()
            snapshot.children.mapNotNull { it.getValue(OrderModel::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun deleteOrder(orderId: String, onComplete: (Boolean) -> Unit) {
        dbRef.child(orderId).removeValue().addOnCompleteListener {
            onComplete(it.isSuccessful)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String, onComplete: (Boolean) -> Unit) {
        dbRef.child(orderId).child("status").setValue(newStatus).addOnCompleteListener {
            onComplete(it.isSuccessful)
        }
    }
}
