package com.example.cakestore.Model

data class RatingModel(
    var ratingId: String="",
    val comment: String = "",
    val date: String = "",
    val itemId: String = "",
    val stars: Int = 0,
    val userId: String = ""
)

