package com.example.cakestore.Admin.ViewModel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import com.example.cakestore.Model.UserModel
import com.example.cakestore.Admin.Repository.UsersRepository

class UsersViewModel : ViewModel() {
    private val usersRepository = UsersRepository()

    private val _users = mutableStateListOf<UserModel>()
    val users: List<UserModel> = _users

    fun fetchUsers() {
        usersRepository.getUsers { fetchedUsers ->
            _users.clear()
            _users.addAll(fetchedUsers)
        }
    }

    fun addUser(user: UserModel, onSuccess: () -> Unit) {
        usersRepository.addUser(user) { success ->
            if (success) {
                onSuccess()
                fetchUsers()
            }
        }
    }

    fun updateUser(user: UserModel, onSuccess: () -> Unit) {
        usersRepository.updateUser(user) { success ->
            if (success) {
                onSuccess()
                fetchUsers()
            }
        }
    }

    fun deleteUser(userId: String, onSuccess: () -> Unit) {
        usersRepository.deleteUser(userId) { success ->
            if (success) {
                onSuccess()
                fetchUsers()
            }
        }
    }
}
