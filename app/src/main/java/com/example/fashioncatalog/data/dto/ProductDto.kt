package com.example.fashioncatalog.data.dto

data class ProductDto(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val brand: String?,      // puede venir nulo en algunos productos
    val thumbnail: String
)