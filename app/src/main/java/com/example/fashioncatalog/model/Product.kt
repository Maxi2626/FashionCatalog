package com.example.fashioncatalog.model

data class Product(
    val id: Int,
    val title: String,
    val brand: String?,
    val price: Double,
    val description: String,
    val category: String,
    val thumbnail: String,
    val sizes: List<String>
)