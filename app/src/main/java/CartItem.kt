package com.example.storeonline

class CartItem {
    data class CartItem(
        val id: String,
        val title: String,
        val price: Double,
        var quantity: Int,
        val imageUrl: String,
    )

}