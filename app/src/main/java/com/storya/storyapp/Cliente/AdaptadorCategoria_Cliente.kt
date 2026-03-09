package com.storya.storyapp.cliente

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.storya.storyapp.modelos.ModeloCategoria
import com.storya.storyapp.databinding.ItemCategoriaClienteBinding

class AdaptadorCategoria_Cliente(
    private val context: Context,
    var categoriaArrayList: ArrayList<ModeloCategoria>
) : RecyclerView.Adapter<AdaptadorCategoria_Cliente.ViewHolder>(), Filterable {

    private var filtroLista: ArrayList<ModeloCategoria> = ArrayList(categoriaArrayList)
    private var filtro: FiltrarCategoria_Cliente? = null

    inner class ViewHolder(val binding: ItemCategoriaClienteBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCategoriaClienteBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val modelo = categoriaArrayList[position]

        //  Mostrar el nombre de la categoría
        holder.binding.ItemNombreCatC.text = modelo.categoria

        //  Obtener los valores reales del modelo
        val idCategoria = modelo.id
        val tituloCategoria = modelo.categoria

        //  Al hacer clic, abrir la actividad correspondiente
        holder.itemView.setOnClickListener {
            val intent = Intent(context, ListaPdfCliente::class.java)
            intent.putExtra("idCategoriaId", idCategoria)
            intent.putExtra("tituloCategoria", tituloCategoria)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = categoriaArrayList.size

    override fun getFilter(): Filter {
        if (filtro == null) {
            filtro = FiltrarCategoria_Cliente(filtroLista, this)
        }
        return filtro as FiltrarCategoria_Cliente
    }
}
