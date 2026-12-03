package com.example.fashioncatalog.ui.catalog

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fashioncatalog.R
import com.example.fashioncatalog.ui.adapter.ProductAdapter
import com.example.fashioncatalog.ui.detail.DetailFragment
import com.example.fashioncatalog.utils.Constantes
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class CatalogFragment : Fragment(R.layout.fragment_catalog) {

    // by viewModels() crea el ViewModel (o recupera el que ya existía)
    private val viewModel: CatalogViewModel by viewModels()

    private lateinit var adapter: ProductAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvProductos = view.findViewById<RecyclerView>(R.id.rvProductos)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val layoutMensaje = view.findViewById<LinearLayout>(R.id.layoutMensaje)
        val tvMensaje = view.findViewById<TextView>(R.id.tvMensaje)
        val btnReintentar = view.findViewById<Button>(R.id.btnReintentar)
        val etBuscar = view.findViewById<EditText>(R.id.etBuscar)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupCategorias)

        // Configuramos el RecyclerView
        adapter = ProductAdapter(emptyList()) { producto -> abrirDetalle(producto.id) }
        rvProductos.layoutManager = LinearLayoutManager(requireContext())
        rvProductos.adapter = adapter

        // El botón vuelve a pedir los datos
        btnReintentar.setOnClickListener { viewModel.actualizar() }

        // Cada vez que el usuario escribe, le avisamos al ViewModel
        etBuscar.doOnTextChanged { texto, _, _, _ ->
            viewModel.buscar(texto.toString())
        }

        // Creamos los chips de categorías
        crearChips(chipGroup)

        // Observamos el estado respetando el ciclo de vida
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { estado ->
                    when (estado) {
                        is CatalogUiState.Cargando -> {
                            progressBar.visibility = View.VISIBLE
                            rvProductos.visibility = View.GONE
                            layoutMensaje.visibility = View.GONE
                        }
                        is CatalogUiState.Exito -> {
                            progressBar.visibility = View.GONE
                            if (estado.productos.isEmpty()) {
                                rvProductos.visibility = View.GONE
                                layoutMensaje.visibility = View.VISIBLE
                                btnReintentar.visibility = View.GONE
                                tvMensaje.text = "No se encontraron productos"
                            } else {
                                layoutMensaje.visibility = View.GONE
                                rvProductos.visibility = View.VISIBLE
                                adapter.actualizarLista(estado.productos)
                            }
                        }
                        is CatalogUiState.SinConexion -> {
                            progressBar.visibility = View.GONE
                            rvProductos.visibility = View.GONE
                            layoutMensaje.visibility = View.VISIBLE
                            btnReintentar.visibility = View.VISIBLE
                            tvMensaje.text = "Sin conexión y sin productos guardados"
                        }
                        is CatalogUiState.Error -> {
                            progressBar.visibility = View.GONE
                            rvProductos.visibility = View.GONE
                            layoutMensaje.visibility = View.VISIBLE
                            btnReintentar.visibility = View.VISIBLE
                            tvMensaje.text = "Ocurrió un error: ${estado.mensaje}"
                        }
                    }
                }
            }
        }
    }

    // Crea un chip "Todas" y uno por cada categoría de Constantes
    private fun crearChips(chipGroup: ChipGroup) {
        // Cada par es (valor que se filtra, texto que se muestra). "" significa todas.
        val categorias = listOf("" to "Todas") + Constantes.CATEGORIAS.map { it to it }
        val categoriaActual = viewModel.categoriaActual()

        for ((valor, texto) in categorias) {
            val chip = layoutInflater.inflate(R.layout.chip_categoria, chipGroup, false) as Chip
            chip.id = View.generateViewId()
            chip.text = texto
            chip.tag = valor
            chipGroup.addView(chip)

            // Marcamos el chip que corresponde a la categoría ya elegida
            if (valor == categoriaActual) {
                chip.isChecked = true
            }
        }

        // Cuando el usuario elige un chip, le avisamos al ViewModel
        chipGroup.setOnCheckedStateChangeListener { grupo, idsMarcados ->
            val id = idsMarcados.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = grupo.findViewById<Chip>(id)
            viewModel.filtrarPorCategoria(chip.tag as String)
        }
    }

    // Reemplaza el catálogo por el detalle. addToBackStack permite volver con el botón Atrás.
    private fun abrirDetalle(idProducto: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DetailFragment.newInstance(idProducto))
            .addToBackStack(null)
            .commit()
    }
}