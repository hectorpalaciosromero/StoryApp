package com.storya.storyapp.administrador

import android.widget.Filter
import com.storya.storyapp.modelos.ModeloCategoria

class FiltroCategoria(
    private val adaptadorCategoria: AdaptadorCategoria,
    private val filtroLista: ArrayList<ModeloCategoria>
) : Filter() {

    override fun performFiltering(constraint: CharSequence?): FilterResults {
        val resultados = FilterResults()

        if (constraint != null && constraint.isNotEmpty()) {
            val filtro = constraint.toString().uppercase()
            val listaFiltrada = ArrayList<ModeloCategoria>()

            // Recorremos la lista original
            for (item in filtroLista) {
                if (item.categoria.uppercase().contains(filtro)) {
                    listaFiltrada.add(item)
                }
            }

            resultados.count = listaFiltrada.size
            resultados.values = listaFiltrada
        } else {
            // Si no se escribió nada, mostramos todo
            resultados.count = filtroLista.size
            resultados.values = filtroLista
        }

        return resultados
    }

    override fun publishResults(constraint: CharSequence?, results: FilterResults) {
        adaptadorCategoria.categoriaArrayList = results.values as ArrayList<ModeloCategoria>
        adaptadorCategoria.notifyDataSetChanged()
    }
}
