package com.example.fashioncatalog.ui.detail

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.example.fashioncatalog.R
import kotlinx.coroutines.launch

class DetailFragment : Fragment(R.layout.fragment_detail) {

    private val viewModel: DetailViewModel by viewModels()

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"

        // Crea el Fragment y le pasa el id del producto a mostrar
        fun newInstance(idProducto: Int): DetailFragment {
            return DetailFragment().apply {
                arguments = bundleOf(ARG_PRODUCT_ID to idProducto)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivProducto = view.findViewById<ImageView>(R.id.ivProducto)
        val tvNombre = view.findViewById<TextView>(R.id.tvNombre)
        val tvMarca = view.findViewById<TextView>(R.id.tvMarca)
        val tvCategoria = view.findViewById<TextView>(R.id.tvCategoria)
        val tvPrecio = view.findViewById<TextView>(R.id.tvPrecio)
        val tvDescripcion = view.findViewById<TextView>(R.id.tvDescripcion)
        val tvTalles = view.findViewById<TextView>(R.id.tvTalles)

        // Le pedimos al ViewModel el producto con el id que recibimos
        val idProducto = requireArguments().getInt(ARG_PRODUCT_ID)
        viewModel.cargarProducto(idProducto)

        // Observamos el producto respetando el ciclo de vida
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.producto.collect { producto ->
                    if (producto != null) {
                        ivProducto.load(producto.thumbnail)
                        tvNombre.text = producto.title
                        tvMarca.text = producto.brand ?: "Sin marca"
                        tvCategoria.text = producto.category
                        tvPrecio.text = "$ ${producto.price}"
                        tvDescripcion.text = producto.description
                        // Los talles son datos locales (la API no los trae)
                        tvTalles.text = producto.sizes.joinToString("   ")
                    }
                }
            }
        }
    }
}