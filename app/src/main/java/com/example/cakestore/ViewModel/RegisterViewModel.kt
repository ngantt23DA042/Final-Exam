package com.example.cakestore.ViewModel

import androidx.lifecycle.ViewModel
import com.example.cakestore.Model.UserModel
import com.google.firebase.database.FirebaseDatabase

class RegisterViewModel : ViewModel() {

    private val database =
        FirebaseDatabase.getInstance().getReference("User")

    fun register(
        email: String,
        password: String,
        address: String,
        phone: String,
        onResult: (Boolean) -> Unit
    ) {
        // ❌ Không được setValue(email) hay setValue(map)
        // ✅ Phải tạo object UserModel

        val userId = database.push().key

        if (userId == null) {
            onResult(false)
            return
        }

        val user = UserModel(
            userId = userId,
            email = email,
            password = password,
            roleId = 2,        // user thường
            address = address,
            phone = phone
        )

        database.child(userId)
            .setValue(user)
            .addOnSuccessListener {
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }
}
