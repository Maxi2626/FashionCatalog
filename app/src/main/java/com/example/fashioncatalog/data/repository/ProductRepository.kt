package com.example.fashioncatalog.data.repository

import androidx.room.withTransaction
import com.example.fashioncatalog.data.api.ProductApi
import com.example.fashioncatalog.data.database.AppDatabase
import com.example.fashioncatalog.data.database.ProductEntity
import com.example.fashioncatalog.data.dto.ProductDto
import com.example.fashioncatalog.model.Product
import com.example.fashioncatalog.utils.Constantes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(
    private val api: ProductApi,
    private val database: AppDatabase
) {

    private val dao = database.productDao()

    // ---------- LECTURA: siempre desde Room ----------

    fun obtenerProductos(): Flow<List<Product>> =
        dao.obtenerTodos().map { lista -> lista.map { it.toProduct() } }

    fun buscarPorNombre(texto: String): Flow<List<Product>> =
        dao.buscarPorNombre(texto).map { lista -> lista.map { it.toProduct() } }

    fun obtenerPorCategoria(categoria: String): Flow<List<Product>> =
        dao.obtenerPorCategoria(categoria).map { lista -> lista.map { it.toProduct() } }

    fun filtrar(texto: String, categoria: String): Flow<List<Product>> =
        dao.filtrar(texto, categoria).map { lista -> lista.map { it.toProduct() } }

    suspend fun obtenerPorId(id: Int): Product? =
        dao.obtenerPorId(id)?.toProduct()

    // ---------- ACTUALIZACIÓN: API -> Room ----------

    // Si algo falla (por ejemplo, sin internet) esta función lanza la excepción
    // y NO modifica la base de datos. El ViewModel se encarga de capturar el error.
    suspend fun actualizarProductos() {
        val entidades = mutableListOf<ProductEntity>()

        // 1. Primero descargamos TODAS las categorías.
        //    Si alguna falla, salimos antes de tocar Room.
        for (categoria in Constantes.CATEGORIAS) {
            val respuesta = api.getProductsByCategory(categoria)
            entidades.addAll(respuesta.products.map { it.toEntity() })
        }

        // 2. Recién con todo descargado, guardamos en una sola transacción:
        //    o se guarda todo, o no se guarda nada.
        database.withTransaction {
            dao.insertarOActualizar(entidades)
        }
    }

    // ---------- CONVERSIONES ----------

    // DTO (lo que manda la API) -> Entity (lo que guarda Room)
    private fun ProductDto.toEntity(): ProductEntity = ProductEntity(
        id = id,
        title = title,
        brand = brand,
        price = price,
        description = description,
        category = category,
        thumbnail = thumbnail,
        sizes = tallesParaCategoria(category),
        fechaActualizacion = System.currentTimeMillis()
    )

    // Entity (Room) -> Product (lo que usa la interfaz)
    private fun ProductEntity.toProduct(): Product = Product(
        id = id,
        title = title,
        brand = brand,
        price = price,
        description = description,
        category = category,
        thumbnail = thumbnail,
        sizes = sizes.split(",")
    )

    // IMPORTANTE: DummyJSON NO trae talles. Estos talles son datos locales
    // de ejemplo que asignamos nosotros según la categoría.
    private fun tallesParaCategoria(categoria: String): String = when (categoria) {
        "mens-shoes" -> "40,41,42,43,44"
        "womens-dresses", "tops" -> "XS,S,M,L"
        "mens-shirts" -> "S,M,L,XL"
        else -> "Único"
    }
}