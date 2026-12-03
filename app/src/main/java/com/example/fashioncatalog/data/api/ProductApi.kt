package com.example.fashioncatalog.data.api

import com.example.fashioncatalog.data.dto.ProductsResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface ProductApi {

    // Equivale a: https://dummyjson.com/products/category/mens-shirts
    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String
    ): ProductsResponse
}