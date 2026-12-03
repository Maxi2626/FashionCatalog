package com.example.fashioncatalog.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    // Inserta productos nuevos. Si el id ya existe, ignora ese producto.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarProductos(productos: List<ProductEntity>)

    // Inserta o actualiza: si el id ya existe, reemplaza el producto.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarOActualizar(productos: List<ProductEntity>)

    // Todos los productos. Al ser Flow, avisa cada vez que la tabla cambia.
    @Query("SELECT * FROM productos ORDER BY title")
    fun obtenerTodos(): Flow<List<ProductEntity>>

    // Busca productos cuyo nombre contenga el texto (ej: "shirt").
    @Query("SELECT * FROM productos WHERE title LIKE '%' || :texto || '%' ORDER BY title")
    fun buscarPorNombre(texto: String): Flow<List<ProductEntity>>

    // Productos de una categoría.
    @Query("SELECT * FROM productos WHERE category = :categoria ORDER BY title")
    fun obtenerPorCategoria(categoria: String): Flow<List<ProductEntity>>

    // Un producto por su id. Devuelve null si no existe.
    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPorId(id: Int): ProductEntity?

    // Combina búsqueda por nombre y filtro por categoría.
    // Con categoria = "" no filtra por categoría. Con texto = "" no filtra por nombre.
    @Query("SELECT * FROM productos WHERE title LIKE '%' || :texto || '%' AND (:categoria = '' OR category = :categoria) ORDER BY title")
    fun filtrar(texto: String, categoria: String): Flow<List<ProductEntity>>
}