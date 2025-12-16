package com.example.cakestore.Reponsitory

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cakestore.Model.CategoryModel
import com.example.cakestore.Model.ItemsModel
import com.example.cakestore.Model.OrderDetailModel
import com.example.cakestore.Model.OrderModel
import com.example.cakestore.Model.RatingModel
import com.example.cakestore.Model.SliderModel
import com.example.cakestore.Model.UserModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener

class MainRepository{
    private val firebaseDatabase=FirebaseDatabase.getInstance()


    fun loadBanner(): LiveData<MutableList<SliderModel>> {
        val listData=MutableLiveData<MutableList<SliderModel>>()
        val ref=firebaseDatabase.getReference("Banner")

        ref.addValueEventListener(object :ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists= mutableListOf<SliderModel>()
                for(childSnapshot in snapshot.children){
                    val item=childSnapshot.getValue(SliderModel::class.java)
                    item?.let { lists.add(it)}
                }
                listData.value=lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
            }

        })
         return listData
    }

    fun loadCategory(): LiveData<MutableList<CategoryModel>> {
        val listData=MutableLiveData<MutableList<CategoryModel>>()
        val ref=firebaseDatabase.getReference("Category")

        ref.addValueEventListener(object :ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                var lists= mutableListOf<CategoryModel>()
                for(childSnapshot in snapshot.children){
                    val item=childSnapshot.getValue(CategoryModel::class.java)
                    item?.let { lists.add(it)}
                }
                listData.value=lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
            }

        })
        return listData
    }
    fun loadPopular(): LiveData<MutableList<ItemsModel>> {
        val listData = MutableLiveData<MutableList<ItemsModel>>()
        val ref = firebaseDatabase.getReference("Items")
        val query: Query = ref.orderByChild("showRecommended").equalTo(true)
        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists = mutableListOf<ItemsModel>()
                for (childSnapshot in snapshot.children) {
                    val item = childSnapshot.getValue(ItemsModel::class.java)
                    item?.itemId = childSnapshot.key // Gán itemId từ key
                    if (item != null) {
                        lists.add(item)
                    }
                }
                listData.value = lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
            }
        })
        return listData
    }

    fun loadFiltered(id:String): LiveData<MutableList<ItemsModel>>{
        val listData=MutableLiveData<MutableList<ItemsModel>>()
        val ref=firebaseDatabase.getReference("Items")
        val query: Query =ref.orderByChild("categoryId").equalTo(id)
        query.addListenerForSingleValueEvent(object :ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists= mutableListOf<ItemsModel>()
                for (childSnapshot in snapshot.children){
                    val list=childSnapshot.getValue(ItemsModel::class.java)
                    if(list != null){
                        lists.add(list)
                    }
                }
                listData.value=lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")

            }

        })
        return listData
    }

    fun loadAllItem(): LiveData<MutableList<ItemsModel>> {
        val listData = MutableLiveData<MutableList<ItemsModel>>()
        val ref = firebaseDatabase.getReference("Items")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists = mutableListOf<ItemsModel>()
                for (childSnapshot in snapshot.children) {
                    val item = childSnapshot.getValue(ItemsModel::class.java)
                    item?.itemId = childSnapshot.key
                    if (item != null) {
                        lists.add(item)
                    }
                }
                listData.value = lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
            }
        })

        return listData
    }
    fun loadSearch(query: String): LiveData<MutableList<ItemsModel>> {
        val listData = MutableLiveData<MutableList<ItemsModel>>()
        val ref = firebaseDatabase.getReference("Items")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lists = mutableListOf<ItemsModel>()

                for (childSnapshot in snapshot.children) {
                    val item = childSnapshot.getValue(ItemsModel::class.java)
                    item?.itemId = childSnapshot.key

                    if (item != null) {
                        val titleMatch = item.title.contains(query, ignoreCase = true)

                        val queryNumber = query.toDoubleOrNull()

                        val itemPrice = item.price?.toDouble()

                        val priceMatch = queryNumber != null && itemPrice != null && itemPrice == queryNumber

                        if (titleMatch || priceMatch) {
                            lists.add(item)
                        }
                    }
                }

                listData.value = lists
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
            }
        })

        return listData
    }


    fun getOrdersByUser(userId: String, callback: (List<OrderModel>) -> Unit) {
        val orderList = mutableListOf<OrderModel>()
        val dbRef = FirebaseDatabase.getInstance().getReference("Order")

        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (orderSnap in snapshot.children) {
                    val order = orderSnap.getValue(OrderModel::class.java)
                    order?.orderId = orderSnap.key ?: ""
                    if (order?.userId == userId) {
                        orderList.add(order)
                    }
                }
                callback(orderList)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(emptyList()) // hoặc log lỗi nếu cần
            }
        })
    }


    fun addOrder(order: OrderModel, callback: (Boolean, String?) -> Unit) {
        val ref = FirebaseDatabase.getInstance().getReference("Order")
        val orderId = ref.push().key
        if (orderId == null) {
            callback(false, null)
            return
        }

        order.orderId = orderId
        ref.child(orderId).setValue(order)
            .addOnSuccessListener { callback(true, orderId) }
            .addOnFailureListener { callback(false, null) }
    }


    fun loadRatingsByItemId(itemId: String): LiveData<List<RatingModel>> {
        val ratingsLiveData = MutableLiveData<List<RatingModel>>()
        val ref = FirebaseDatabase.getInstance().getReference("Rating")
        val query = ref.orderByChild("itemId").equalTo(itemId)

        query.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val ratings = mutableListOf<RatingModel>()
                for (child in snapshot.children) {
                    val rating = child.getValue(RatingModel::class.java)
                    rating?.let { ratings.add(it) }
                }
                ratingsLiveData.value = ratings
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Error: ${error.message}")
                ratingsLiveData.value = emptyList()
            }
        })

        return ratingsLiveData
    }

    fun addRating(rating: RatingModel, callback: (Boolean) -> Unit) {
        val dbRef = FirebaseDatabase.getInstance().getReference("Rating")

        // Kiểm tra người dùng đã đánh giá chưa
        dbRef.orderByChild("itemId").equalTo(rating.itemId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var alreadyRated = false
                    for (child in snapshot.children) {
                        val existing = child.getValue(RatingModel::class.java)
                        if (existing?.userId == rating.userId) {
                            alreadyRated = true
                            break
                        }
                    }

                    if (alreadyRated) {
                        callback(false)
                    } else {
                        val ratingId = dbRef.push().key ?: return callback(false)
                        rating.ratingId = ratingId

                        dbRef.child(ratingId).setValue(rating)
                            .addOnSuccessListener { callback(true) }
                            .addOnFailureListener { callback(false) }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(false)
                }
            })
    }

    fun getOrderDetailsByOrderId(orderId: String, callback: (List<OrderDetailModel>) -> Unit) {
        val dbRef = FirebaseDatabase.getInstance().getReference("OrderDetail")
        val orderDetails = mutableListOf<OrderDetailModel>()

        dbRef.orderByChild("orderId").equalTo(orderId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (detailSnap in snapshot.children) {
                        val detail = detailSnap.getValue(OrderDetailModel::class.java)
                        detail?.let {
                            it.orderDetailId = detailSnap.key.toString()
                            orderDetails.add(it)
                        }
                    }
                    callback(orderDetails)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(emptyList())
                }
            })
    }

    fun getItemById(itemId: String, callback: (ItemsModel?) -> Unit) {
        val ref = FirebaseDatabase.getInstance().getReference("Items").child(itemId)
        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val item = snapshot.getValue(ItemsModel::class.java)
                callback(item)
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null)
            }
        })
    }

    fun loadUser(userId: String, callback: (UserModel?) -> Unit) {
        val ref = firebaseDatabase.getReference("User")

        ref.orderByChild("userId").equalTo(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (childSnapshot in snapshot.children) {
                        val user = childSnapshot.getValue(UserModel::class.java)
                        callback(user)
                        return
                    }
                    callback(null)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseError", "Error loading user: ${error.message}")
                    callback(null)
                }
            })
    }

    fun updateUser(user: UserModel, callback: (Boolean) -> Unit) {
        val ref = firebaseDatabase.getReference("User")

        ref.orderByChild("userId").equalTo(user.userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    for (childSnapshot in snapshot.children) {
                        val key = childSnapshot.key
                        if (key != null) {
                            ref.child(key).setValue(user)
                                .addOnSuccessListener {
                                    callback(true)
                                }
                                .addOnFailureListener {
                                    callback(false)
                                }
                            return
                        }
                    }
                    callback(false)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseError", "Error updating user: ${error.message}")
                    callback(false)
                }
            })
    }
    private val favoritesRef = firebaseDatabase.getReference("Favorite")

    fun addFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        val userFavoritesRef = favoritesRef.child(userId).child(itemId)
        userFavoritesRef.setValue(true)
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    fun isFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        val userFavoritesRef = favoritesRef.child(userId).child(itemId)
        userFavoritesRef.get()
            .addOnSuccessListener { snapshot ->
                callback(snapshot.exists())
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    fun removeFavorite(userId: String, itemId: String, callback: (Boolean) -> Unit) {
        val userFavoritesRef = favoritesRef.child(userId).child(itemId)
        userFavoritesRef.removeValue()
            .addOnSuccessListener {
                callback(true)
            }
            .addOnFailureListener {
                callback(false)
            }
    }



    fun getFavorites(userId: String, callback: (List<ItemsModel>) -> Unit) {
        val userFavoritesRef = FirebaseDatabase.getInstance().getReference("Favorite").child(userId)
        val itemRef = FirebaseDatabase.getInstance().getReference("Items")

        userFavoritesRef.get().addOnSuccessListener { favSnapshot ->
            val favoriteIds = favSnapshot.children.mapNotNull { it.key }

            itemRef.get().addOnSuccessListener { itemsSnapshot ->
                val result = mutableListOf<ItemsModel>()
                for (child in itemsSnapshot.children) {
                    val item = child.getValue(ItemsModel::class.java)
                    if (item != null && favoriteIds.contains(child.key)) {
                        item.itemId = child.key
                        result.add(item)
                    }
                }
                callback(result)
            }.addOnFailureListener {
                callback(emptyList())
            }
        }.addOnFailureListener {
            callback(emptyList())
        }
    }



}




