package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.FavoriteModel
import com.example.cakestore.Model.ItemsModel
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class FavoriteRepository {

    fun getAllFavorites(callback: (List<FavoriteModel>) -> Unit) {
        val favoriteRef = FirebaseDatabase.getInstance().getReference("Favorite")
        val itemRef = FirebaseDatabase.getInstance().getReference("Items")

        favoriteRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userFavoritesMap = mutableMapOf<String, List<String>>()

                snapshot.children.forEach { userNode ->
                    val userId = userNode.key ?: return@forEach
                    val itemIds = userNode.children.mapNotNull { it.key }
                    userFavoritesMap[userId] = itemIds
                }

                itemRef.get().addOnSuccessListener { itemsSnapshot ->
                    val result = mutableListOf<FavoriteModel>()

                    for ((userId, itemIds) in userFavoritesMap) {
                        for (itemSnap in itemsSnapshot.children) {
                            val itemId = itemSnap.key
                            if (itemId != null && itemIds.contains(itemId)) {
                                val item = itemSnap.getValue(ItemsModel::class.java)
                                if (item != null) {
                                    item.itemId = itemId
                                    result.add(FavoriteModel(userId, item))
                                }
                            }
                        }
                    }

                    callback(result)
                }.addOnFailureListener {
                    callback(emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList())
            }
        })
    }
}
