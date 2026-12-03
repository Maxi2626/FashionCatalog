package com.example.fashioncatalog.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashioncatalog.data.api.RetrofitClient
import com.example.fashioncatalog.data.database.AppDatabase
import com.example.fashioncatalog.data.repository.ProductRepository
import com.example.fashioncatalog.model.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.io.IOException

// Los cuatro estados posibles de la pantalla del catálogo
sealed class CatalogUiState {
    object Cargando : CatalogUiState()
    data class Exito(val productos: List<Product>) : CatalogUiState()
    object SinConexion : CatalogUiState()
    data class Error(val mensaje: String) : CatalogUiState()
}

class CatalogViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProductRepository(
        RetrofitClient.productApi,
        AppDatabase.getDatabase(application)
    )

    // _uiState se modifica solo acá adentro; uiState es de solo lectura para el Fragment
    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Cargando)
    val uiState: StateFlow<CatalogUiState> = _uiState

    // Filtros elegidos por el usuario. Texto vacío = sin búsqueda. Categoría vacía = todas.
    private val textoBusqueda = MutableStateFlow("")
    private val categoriaSeleccionada = MutableStateFlow("")

    init {
        observarProductos()
        actualizar()
    }

    // Lo llama el Fragment cuando el usuario escribe en la barra de búsqueda
    fun buscar(texto: String) {
        textoBusqueda.value = texto.trim()
    }

    // Lo llama el Fragment cuando el usuario elige una categoría ("" = todas)
    fun filtrarPorCategoria(categoria: String) {
        categoriaSeleccionada.value = categoria
    }

    // Permite al Fragment marcar el chip correcto si la pantalla se recrea (por ejemplo, al rotar)
    fun categoriaActual(): String = categoriaSeleccionada.value

    // Escucha a Room: cada vez que la tabla o los filtros cambian, llega la lista nueva
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observarProductos() {
        viewModelScope.launch {
            combine(textoBusqueda, categoriaSeleccionada) { texto, categoria ->
                Pair(texto, categoria)
            }.flatMapLatest { (texto, categoria) ->
                repository.filtrar(texto, categoria)
            }.collect { lista ->
                // Una lista vacía solo se muestra si ya estábamos en Exito
                // (por ejemplo, una búsqueda sin resultados). Si no, el estado lo decide actualizar().
                if (lista.isNotEmpty() || _uiState.value is CatalogUiState.Exito) {
                    _uiState.value = CatalogUiState.Exito(lista)
                }
            }
        }
    }

    // Lista actual de Room con los filtros aplicados
    private suspend fun listaActual(): List<Product> =
        repository.filtrar(textoBusqueda.value, categoriaSeleccionada.value).first()

    // Pide datos nuevos a la API y los guarda en Room (también se usa para reintentar)
    fun actualizar() {
        viewModelScope.launch {
            // Si ya hay productos en pantalla, no mostramos el indicador de carga
            if (_uiState.value !is CatalogUiState.Exito) {
                _uiState.value = CatalogUiState.Cargando
            }

            try {
                repository.actualizarProductos()
                _uiState.value = CatalogUiState.Exito(listaActual())
            } catch (e: IOException) {
                // Falla de red: si hay productos guardados los seguimos mostrando
                val hayGuardados = repository.obtenerProductos().first().isNotEmpty()
                _uiState.value = if (hayGuardados) {
                    CatalogUiState.Exito(listaActual())
                } else {
                    CatalogUiState.SinConexion
                }
            } catch (e: Exception) {
                // Cualquier otro error
                val hayGuardados = repository.obtenerProductos().first().isNotEmpty()
                _uiState.value = if (hayGuardados) {
                    CatalogUiState.Exito(listaActual())
                } else {
                    CatalogUiState.Error(e.message ?: "Error desconocido")
                }
            }
        }
    }
}