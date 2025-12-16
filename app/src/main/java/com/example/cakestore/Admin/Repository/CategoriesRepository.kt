package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.CategoryModel
import com.google.firebase.database.*

class CategoriesRepository {

    private val database = FirebaseDatabase.getInstance()
    private val categoriesRef = database.getReference("Category")

    fun getCategories(onResult: (List<CategoryModel>) -> Unit) {
        categoriesRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val categoryList = mutableListOf<CategoryModel>()
                for (categorySnapshot in snapshot.children) {
                    val category = categorySnapshot.getValue(CategoryModel::class.java)
                    category?.let { categoryList.add(it) }
                }
                onResult(categoryList)
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(emptyList())
            }
        })
    }

    fun addCategory(category: CategoryModel, onComplete: (Boolean) -> Unit) {
        val newCategoryRef = categoriesRef.push()
        val categoryWithId = category.copy(id = newCategoryRef.key.hashCode())
        newCategoryRef.setValue(categoryWithId)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun updateCategory(category: CategoryModel, onComplete: (Boolean) -> Unit) {
        val idStr = category.id.toString()
        categoriesRef.child(idStr).setValue(category)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }

    fun deleteCategory(categoryId: Int, onComplete: (Boolean) -> Unit) {
        categoriesRef.child(categoryId.toString()).removeValue()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
