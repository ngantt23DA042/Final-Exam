package com.example.cakestore.Model

import java.io.Serializable

data class ItemsModel(
    var itemId: String? = null,
    var title:String="",
    var description:String="",
    var picUrl: List<String> = ArrayList(),
    var model:ArrayList<String> = ArrayList(),
    var price:Double=0.0,
    var numberInCart:Int=0,
    var showRecommended:Boolean=false,
    var categoryId:String ="",
) : Serializable


