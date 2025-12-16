package com.example.cakestore.ViewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.cakestore.Model.UserModel
import com.example.cakestore.Reponsitory.UserRepository

class LoginViewModel : ViewModel() {

    private val userRepo = UserRepository()
    val loginResult = MutableLiveData<UserModel?>(null)
    val loginError = MutableLiveData<String?>(null)

    fun login(email: String, password: String) {
        userRepo.login(email, password) { user, error ->
            if (user != null) {
                loginResult.value = user
                loginError.value = null
            } else {
                loginResult.value = null
                loginError.value = error ?: "Lỗi không xác định"
            }
        }
    }
}
