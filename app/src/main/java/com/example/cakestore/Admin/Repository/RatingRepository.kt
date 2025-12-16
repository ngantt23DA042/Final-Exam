package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.RatingModel
import com.example.cakestore.Model.ItemsModel
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class RatingRepository {

    private val database = FirebaseDatabase.getInstance()
    private val ratingsRef = database.getReference("Rating")
    private val itemsRef = database.getReference("Items")

    suspend fun getRatings(): List<RatingModel> {
        return try {
            val snapshot = ratingsRef.get().await()
            val ratingList = mutableListOf<RatingModel>()
            for (ratingSnapshot in snapshot.children) {
                val rating = ratingSnapshot.getValue(RatingModel::class.java)
                rating?.let { ratingList.add(it) }
            }
            ratingList
        } catch (e: Exception) {
            emptyList<RatingModel>()
        }
    }

    suspend fun getItems(): List<ItemsModel> {
        return try {
            val snapshot = itemsRef.get().await()
            val itemList = mutableListOf<ItemsModel>()
            for (itemSnapshot in snapshot.children) {
                val item = itemSnapshot.getValue(ItemsModel::class.java)
                item?.let { itemList.add(it) }
            }
            itemList
        } catch (e: Exception) {
            emptyList<ItemsModel>()
        }
    }
}
