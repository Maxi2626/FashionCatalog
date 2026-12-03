package com.example.fashioncatalog.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity convierte esta clase en una tabla. tableName es el nombre de la tabla.
@Entity(tableName = "productos")
data class ProductEntity(
    @PrimaryKey val id: Int,          // el id viene de la API, no se autogenera
    val title: String,
    val brand: String?,               // puede ser nulo
    val price: Double,
    val description: String,
    val category: String,
    val thumbnail: String,
    val sizes: String,                // talles separados por coma, ej: "S,M,L"
    val fechaActualizacion: Long      // cuándo se guardó, en milisegundos
)