package com.storya.storyapp.cliente

import android.widget.Filter
import com.storya.storyapp.administrador.AdaptadorPdfAdmin
import com.storya.storyapp.modelos.Modelopdf

class FiltrarPdfCliente : Filter {
    var filtroList : ArrayList <Modelopdf>
    var adaptadorPdfCliente : AdaptadorPdfCliente

    constructor(filtroList: ArrayList<Modelopdf>, adaptadorPdfCliente: AdaptadorPdfCliente) {
        this.filtroList = filtroList
        this.adaptadorPdfCliente = adaptadorPdfCliente
    }

    override fun performFiltering(libro: CharSequence?): FilterResults? {
        var libro : CharSequence?= libro
        val resultados = FilterResults()
        if (libro != null && libro.isNotEmpty()){
            libro = libro.toString().lowercase()
            val modeloFiltado = ArrayList<Modelopdf>()
            for (i in filtroList.indices) {
                if (filtroList[i].titulo.lowercase().contains(libro)) {
                    modeloFiltado.add(filtroList[i])
                }

            }
            resultados.count = modeloFiltado.size
            resultados.values = modeloFiltado

        }
        else{
            resultados.count = filtroList.size
            resultados.values = filtroList

        }
        return resultados
    }

    override fun publishResults(
        constraint: CharSequence?,
        resultados: FilterResults
    ) {
        adaptadorPdfCliente.pdfArrayList = resultados.values as ArrayList<Modelopdf>
        adaptadorPdfCliente.notifyDataSetChanged()
    }
}