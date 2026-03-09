package com.storya.storyapp.cliente

import android.widget.Filter
import android.widget.Filter.FilterResults
import com.storya.storyapp.administrador.AdaptadorCategoria
import com.storya.storyapp.modelos.ModeloCategoria

class FiltrarCategoria_Cliente : Filter{
    private val adaptadorCategoriaCliente: AdaptadorCategoria_Cliente
    private val filtroLista: ArrayList<ModeloCategoria>

    constructor(filtroLista: ArrayList<ModeloCategoria>, adaptadorCategoriaCliente: AdaptadorCategoria_Cliente) : super(){
        this.filtroLista = filtroLista
        this.adaptadorCategoriaCliente = adaptadorCategoriaCliente
    }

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
        adaptadorCategoriaCliente.categoriaArrayList = results.values as ArrayList<ModeloCategoria>

        adaptadorCategoriaCliente.notifyDataSetChanged()
    }
}