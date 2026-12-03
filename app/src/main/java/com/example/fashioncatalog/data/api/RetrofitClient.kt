package com.example.fashioncatalog.data.api

import com.example.fashioncatalog.utils.Constantes
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val productApi: ProductApi by lazy {
        Retrofit.Builder()
            .baseUrl(Constantes.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> objetos Kotlin
            .build()
            .create(ProductApi::class.java)
    }
}