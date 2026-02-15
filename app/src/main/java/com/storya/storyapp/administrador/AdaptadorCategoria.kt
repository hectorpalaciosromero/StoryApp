package com.storya.storyapp.administrador

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import com.storya.storyapp.databinding.ItemCategoriaAdminBinding
import android.util.Log
import com.storya.storyapp.Modelos.ModeloCategoria

class AdaptadorCategoria(
    private val mContext: Context,
    var categoriaArrayList: ArrayList<ModeloCategoria>
) : RecyclerView.Adapter<AdaptadorCategoria.HolderCategoria>(), Filterable {

    private var filtroLista: ArrayList<ModeloCategoria> = ArrayList(categoriaArrayList)
    private var filtro: FiltroCategoria? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderCategoria {
        val binding = ItemCategoriaAdminBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return HolderCategoria(binding)
    }

    override fun onBindViewHolder(holder: HolderCategoria, position: Int) {
        val modelo = categoriaArrayList[position]
        val id = modelo.id
        val categoria = modelo.categoria

        holder.binding.ItemNombreCatA.text = categoria

        // Acción del botón eliminar con confirmación
        holder.binding.EliminarCat.setOnClickListener {
            AlertDialog.Builder(mContext)
                .setTitle("Eliminar categoría")
                .setMessage("¿Deseas eliminar '$categoria'?")
                .setPositiveButton("Sí") { _, _ ->
                    eliminarCategoria(id)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Acción al hacer clic en todo el itemView
        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, ListaPdfAdmin::class.java)
            intent.putExtra("idCategoria", id)
            intent.putExtra("tituloCategoria", categoria)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = categoriaArrayList.size

    override fun getFilter(): Filter {
        if (filtro == null) {
            filtro = FiltroCategoria(this, filtroLista)
        }
        return filtro!!
    }

    private fun eliminarCategoria(id: String?) {
        Log.d("AdaptadorCategoria", "Intentando eliminar ID: '$id'")

        if (id.isNullOrEmpty()) {
            Toast.makeText(mContext, "Error: esta categoría aún no tiene un ID asignado. Actualiza la lista.", Toast.LENGTH_SHORT).show()
            return
        }

        val ref = FirebaseDatabase.getInstance().getReference("Categorias")
        ref.child(id)
            .removeValue()
            .addOnSuccessListener {
                // Buscar posición del item eliminado
                val posicion = categoriaArrayList.indexOfFirst { it.id == id }

                if (posicion != -1 && posicion < categoriaArrayList.size) {
                    categoriaArrayList.removeAt(posicion)
                }

                // Refrescamos todo para evitar inconsistencias
                notifyDataSetChanged()

                Toast.makeText(mContext, "Categoría eliminada correctamente", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(mContext, "Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }





    inner class HolderCategoria(val binding: ItemCategoriaAdminBinding) :
        RecyclerView.ViewHolder(binding.root)
}
