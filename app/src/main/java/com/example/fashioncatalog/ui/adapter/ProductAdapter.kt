package com.example.fashioncatalog.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.fashioncatalog.R
import com.example.fashioncatalog.model.Product

class ProductAdapter(
    private var productos: List<Product>,
    private val onProductoClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    // El ViewHolder guarda las vistas de una fila para no buscarlas cada vez
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProducto: ImageView = itemView.findViewById(R.id.ivProducto)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvMarca: TextView = itemView.findViewById(R.id.tvMarca)
        val tvCategoria: TextView = itemView.findViewById(R.id.tvCategoria)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
    }

    // Crea la vista de una fila a partir de item_product.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(vista)
    }

    // Completa la fila con los datos del producto que está en esa posición
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val producto = productos[position]

        holder.tvNombre.text = producto.title
        holder.tvMarca.text = producto.brand ?: "Sin marca"
        holder.tvCategoria.text = producto.category
        holder.tvPrecio.text = "$ ${producto.price}"

        // Coil descarga y muestra la imagen desde la URL
        holder.ivProducto.load(producto.thumbnail)

        // Al tocar la tarjeta, avisamos qué producto se eligió
        holder.itemView.setOnClickListener { onProductoClick(producto) }
    }

    // Cantidad de filas que tiene la lista
    override fun getItemCount(): Int = productos.size

    // Reemplaza la lista y avisa al RecyclerView que se redibuje
    fun actualizarLista(nuevaLista: List<Product>) {
        productos = nuevaLista
        notifyDataSetChanged()
    }
}