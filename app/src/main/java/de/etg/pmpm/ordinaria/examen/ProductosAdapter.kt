package de.etg.pmpm.ordinaria.examen

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.etg.pmpm.ordinaria.examen.database.ProductosEntity

class ProductosAdapter (
    private var lista : List<ProductosEntity>): RecyclerView.Adapter<ProductosAdapter.ViewHolder>() {
    inner class ViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvData: TextView = view.findViewById(R.id.tvData)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val producto = lista[position]
        holder.tvName.text = producto.name
        holder.tvData.text = producto.data
    }

    override fun getItemCount(): Int= lista.size

    fun actualizarProductos(nuevaLista: List<ProductosEntity>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
