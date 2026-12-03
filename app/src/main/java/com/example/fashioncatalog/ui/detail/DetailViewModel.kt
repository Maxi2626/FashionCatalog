package com.example.fashioncatalog.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashioncatalog.data.api.RetrofitClient
import com.example.fashioncatalog.data.database.AppDatabase
import com.example.fashioncatalog.data.repository.ProductRepository
import com.example.fashioncatalog.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(
        RetrofitClient.productApi,
        AppDatabase.getDatabase(application)
    )

    // null mientras se carga (o si el producto no existe)
    private val _producto = MutableStateFlow<Product?>(null)
    val producto: StateFlow<Product?> = _producto

    // Busca el producto en Room. Si ya lo tenemos cargado, no lo vuelve a pedir.
    fun cargarProducto(id: Int) {
        if (_producto.value != null) return
        viewModelScope.launch {
            _producto.value = repository.obtenerPorId(id)
        }
    }
}