package com.acme.shop.data

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val inStock: Boolean,
)
