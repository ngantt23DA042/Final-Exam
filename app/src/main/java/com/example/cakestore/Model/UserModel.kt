package com.example.cakestore.Model

data class UserModel(
    val userId: String = "",
    val name: String = "",      // ✅ thêm tên
    val email: String = "",
    val password: String = "",
    val roleId: Int = 2,
    val address: String = "",
    val phone: String = ""
)


