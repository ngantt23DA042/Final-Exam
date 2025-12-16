package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.ItemsModel
import com.google.firebase.database.*

class ItemsReponsity {

    private val database = FirebaseDatabase.getInstance()
    private val itemsRef = database.getReference("Items")

    fun getItems(onResult: (List<ItemsModel>) -> Unit) {
        itemsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val itemList = mutableListOf<ItemsModel>()
                for (itemSnapshot in snapshot.children) {
                    val item = itemSnapshot.getValue(ItemsModel::class.java)
                    item?.let { itemList.add(it) }
                }
                onResult(itemList)
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(emptyList())
            }
        })
    }

    fun updateItem(item: ItemsModel, onComplete: (Boolean) -> Unit) {
        item.itemId?.let { id ->
            itemsRef.child(id).setValue(item)
                .addOnSuccessListener { onComplete(true) }
                .addOnFailureListener { onComplete(false) }
        } ?: onComplete(false)
    }

    fun addItem(item: ItemsModel, onComplete: (Boolean) -> Unit) {
        val newItemRef = itemsRef.push() // Tạo ID mới tự động
        item.itemId = newItemRef.key // Gán ID cho sản phẩm
        newItemRef.setValue(item)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteItem(itemId: String, onComplete: (Boolean) -> Unit) {
        itemsRef.child(itemId).removeValue()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }




}
