package com.storya.storyapp.Cliente

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.storya.storyapp.administrador.ActualizarLibro
import com.storya.storyapp.administrador.AdaptadorPdfAdmin
import com.storya.storyapp.administrador.FiltroPdfAdmin
import com.storya.storyapp.administrador.MisFunciones
import com.storya.storyapp.Modelos.Modelopdf
import com.storya.storyapp.databinding.ItemLibroAdminBinding

class AdaptadorPdfCliente : RecyclerView.Adapter<AdaptadorPdfCliente.HolderPdfCliente>, Filterable {

    private lateinit var binding: ItemLibroAdminBinding

    private var m_context : Context
    public var pdfArrayList : ArrayList<Modelopdf>
    private var filtroLibro : ArrayList <Modelopdf>
    private var filtro : FiltrarPdfCliente?=null




    constructor(m_context: Context, pdfArrayList: ArrayList<Modelopdf>) : super() {
        this.m_context = m_context
        this.pdfArrayList = pdfArrayList
        this.filtroLibro = pdfArrayList
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HolderPdfCliente {
        binding = ItemLibroAdminBinding.inflate(LayoutInflater.from(m_context), parent, false)
        return HolderPdfCliente(binding.root)

    }

    override fun onBindViewHolder(
        holder: HolderPdfCliente,
        position: Int
    ) {
        val modelo = pdfArrayList[position]
        val pdfid = modelo.id
        val categoriaId = modelo.categoria
        val titulo = modelo.titulo
        val descripcion = modelo.descripcion
        val pdfUrl = modelo.url
        val tiempo = modelo.tiempo

        val formatoTiempo = MisFunciones.formatoTiempo(tiempo)

        holder.Txt_titulo_libro_item.text = titulo
        holder.Txt_descripcion_libro_item.text = descripcion
        holder.Txt_fecha_libro_admin.text = formatoTiempo

        MisFunciones.CargarCategoria(categoriaId, holder.Txt_categoria_libro_admin)
        MisFunciones.cargarPdfUrl(pdfUrl, titulo, holder.VisualizadorPDF, holder.progressBar, null)
        MisFunciones.CargarTamanioPdf(pdfUrl, titulo, holder.Txt_tamanio_libro_admin)

        holder.itemView.setOnClickListener {
            val intent = Intent(m_context, DetalleLibro_Cliente::class.java)
            intent.putExtra("idLibro", pdfid)
            m_context.startActivity(intent)
        }

    }


    override fun getItemCount(): Int {
        return pdfArrayList.size

    }

    override fun getFilter(): Filter? {
        if(filtro== null){
            filtro = FiltrarPdfCliente(filtroLibro, this)

        }
        return filtro as FiltrarPdfCliente
    }


    inner class HolderPdfCliente (itemView: View) : RecyclerView.ViewHolder(itemView){

        val VisualizadorPDF = binding.VisualizadorPDF
        val progressBar = binding.progressBar
        val Txt_titulo_libro_item = binding.TxtTituloLibroItem
        val Txt_descripcion_libro_item = binding.TxtDescripcionLibroItem
        val Txt_categoria_libro_admin = binding.TxtCategoriaLibroAdmin
        val Txt_tamanio_libro_admin = binding.TxtTamanioLibroAdmin
        val Txt_fecha_libro_admin = binding.TxtFechaLibroAdmin
        val Ib_mas_opciones = binding.IbMasOpciones




    }

}

