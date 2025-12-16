package com.example.cakestore.Admin.Repository

import com.example.cakestore.Model.UserModel
import com.google.firebase.database.*

class UsersRepository {

    private val database = FirebaseDatabase.getInstance()
    private val usersRef = database.getReference("User")

    // Lọc người dùng có roleId = 2
    fun getUsers(onResult: (List<UserModel>) -> Unit) {
        usersRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val userList = mutableListOf<UserModel>()
                for (userSnapshot in snapshot.children) {
                    val user = userSnapshot.getValue(UserModel::class.java)

                    // Kiểm tra roleId = 2 trước khi thêm vào danh sách
                    if (user?.roleId == 2) {
                        userList.add(user)
                    }
                }
                onResult(userList)
            }

            override fun onCancelled(error: DatabaseError) {
                onResult(emptyList())
            }
        })
    }

    fun addUser(user: UserModel, onComplete: (Boolean) -> Unit) {
        val newUserRef = usersRef.push()
        val generatedId = newUserRef.key ?: return onComplete(false)
        val userWithId = user.copy(userId = generatedId)

        newUserRef.setValue(userWithId)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }


    fun updateUser(user: UserModel, onComplete: (Boolean) -> Unit) {
        if (user.userId.isBlank()) {
            onComplete(false) // Không cập nhật nếu thiếu ID
            return
        }

        usersRef.child(user.userId).setValue(user)
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }


    // Xóa người dùng
    fun deleteUser(userId: String, onComplete: (Boolean) -> Unit) {
        usersRef.child(userId).removeValue()
            .addOnSuccessListener { onComplete(true) }
            .addOnFailureListener { onComplete(false) }
    }
}
