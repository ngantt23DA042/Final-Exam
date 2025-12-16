package com.example.cakestore.Admin.Repository

import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class AdminRepository(
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {

    suspend fun getTotalProducts(): Int {
        return getCount("Items")
    }

    suspend fun getTotalUsers(): Int {
        return getCount("User")
    }

    suspend fun getTotalOrders(): Int {
        return getCount("Order")
    }

    suspend fun getTotalCategories(): Int {
        return getCount("Category")
    }

    suspend fun getTotalRatings(): Int {
        return getCount("Rating")
    }

    private suspend fun getCount(nodeName: String): Int {
        return try {
            val snapshot = database.reference.child(nodeName).get().await()
            snapshot.childrenCount.toInt()
        } catch (e: Exception) {
            e.printStackTrace()
            0
        }
    }
}
