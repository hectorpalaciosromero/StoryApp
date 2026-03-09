package com.storya.storyapp.administrador

import android.widget.Filter
import com.storya.storyapp.modelos.Modelopdf

class FiltroPdfAdmin : Filter {

    var filtroList : ArrayList <Modelopdf>
    var adaptadorPdfAdmin : AdaptadorPdfAdmin

    constructor(filtroList: ArrayList<Modelopdf>, adaptadorPdfAdmin: AdaptadorPdfAdmin) {
        this.filtroList = filtroList
        this.adaptadorPdfAdmin = adaptadorPdfAdmin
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
        adaptadorPdfAdmin.pdfArrayList = resultados.values as ArrayList<Modelopdf>
        adaptadorPdfAdmin.notifyDataSetChanged()
    }

}