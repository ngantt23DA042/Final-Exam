package com.example.cakestore.ViewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.cakestore.Model.CategoryModel
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Model.OrderDetailModel
import com.example.cakestore.Model.OrderModel
import com.example.cakestore.Model.RatingModel
import com.example.cakestore.Model.SliderModel
import com.example.cakestore.Model.UserModel
import com.example.cakestore.Reponsitory.MainRepository
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainViewModel():ViewModel() {

    private val database =
        FirebaseDatabase.getInstance().getReference("Items")
    private val repository = MainRepository()

    private val _orders = MutableLiveData<List<OrderModel>>()
    val orders: LiveData<List<OrderModel>> = _orders

    fun getOrdersByUser(userId: String) {
        repository.getOrdersByUser(userId) { result ->
            _orders.value = result
        }
    }

    fun addOrder(order: OrderModel, callback: (Boolean, Any?) -> Unit) {
        repository.addOrder(order, callback)
    }


    fun loadBanner(): LiveData<MutableList<SliderModel>> {
        return repository.loadBanner()
    }

    fun loadCategory(): LiveData<MutableList<CategoryModel>> {
        return repository.loadCategory()
    }

    fun loadPopular(): LiveData<List<ItemsModel>> {
        val result = MutableLiveData<List<ItemsModel>>()

        database.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<ItemsModel>()
                for (child in snapshot.children) {
                    val item = child.getValue(ItemsModel::class.java)
                    if (item != null) {
                        list.add(item)
                    }
                }

                // popular = showRecommended == true
                val popularList = list.filter { it.showRecommended }

                // fallback nếu không có popular
                result.value =
                    if (popularList.isNotEmpty()) popularList
                    else list.take(5)
            }

            override fun onCancelled(error: DatabaseError) {
                result.value = emptyList()
            }
        })

        return result
    }



    fun loadFiltered(id: String): LiveData<MutableList<ItemsModel>> {
        return repository.loadFiltered(id)
    }

    fun loadAllItem(): LiveData<MutableList<ItemsModel>> {
        return repository.loadAllItem()
    }

    fun loadSearch(query: String): LiveData<MutableList<ItemsModel>> {
        return repository.loadSearch(query)
    }

    fun loadRatingsByItemId(itemId: String): LiveData<List<RatingModel>> {
        return repository.loadRatingsByItemId(itemId)
    }

    fun addRating(rating: RatingModel, onResult: (Boolean) -> Unit) {
        repository.addRating(rating) { success ->
            onResult(success)
        }
    }

    fun getOrderDetailsByOrderId(orderId: String, callback: (List<OrderDetailModel>) -> Unit) {
        repository.getOrderDetailsByOrderId(orderId) { result ->
            callback(result)
        }
    }

    fun getItemById(itemId: String, callback: (ItemsModel?) -> Unit) {
        repository.getItemById(itemId, callback)
    }

    private val _user = MutableLiveData<UserModel?>()
    val user: LiveData<UserModel?> = _user

    fun loadUser(userId: String) {
        repository.loadUser(userId) { result ->
            _user.value = result
        }
    }

    fun updateUser(user: UserModel) {
        repository.updateUser(user) { success ->
            if (success) {
                _user.value = user
            } else {
            }
        }
    }

    fun addFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        repository.addFavorite(userId, itemId, callback)
    }

    fun isFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        repository.isFavorite(userId, itemId, callback)
    }

    fun removeFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        repository.removeFavorite(userId, itemId, callback)
    }

    val favoriteItems = mutableStateOf(listOf<ItemsModel>())

    fun loadFavorites(userId: String) {
        repository.getFavorites(userId) { result ->
            favoriteItems.value = result
        }
    }



}