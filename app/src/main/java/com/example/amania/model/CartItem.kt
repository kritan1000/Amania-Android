package com.example.amania.model

data class CartItem(
    val productId: Int = 0,
    val productName: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val size: String = "",
    val imageUrl: String = ""
) 