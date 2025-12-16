package com.example.cakestore.Reponsitory

import com.example.cakestore.Model.UserModel
import com.google.firebase.database.FirebaseDatabase

class UserRepository {

    private val database = FirebaseDatabase.getInstance()
    private val userRef = database.getReference("User")

    fun registerUser(user: UserModel, callback: (Boolean) -> Unit) {
        val userId = userRef.push().key ?: return callback(false)
        userRef.child(userId).setValue(user)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    fun login(email: String, password: String, callback: (UserModel?, String?) -> Unit) {
        userRef.get()
            .addOnSuccessListener { dataSnapshot ->
                for (snapshot in dataSnapshot.children) {
                    val user = snapshot.getValue(UserModel::class.java)
                    if (user?.email == email) {
                        if (user.password == password) {
                            callback(user, null)
                        } else {
                            callback(null, "Password error")
                        }
                        return@addOnSuccessListener
                    }
                }
                callback(null, "Please fill in all information")
            }
            .addOnFailureListener {
                callback(null, "Error Firebase: ${it.message}")
            }
    }

}
