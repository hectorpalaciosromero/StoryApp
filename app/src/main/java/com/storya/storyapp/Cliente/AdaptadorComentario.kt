package com.storya.storyapp.Cliente

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.*
import com.storya.storyapp.Modelos.ModeloComentario
import com.storya.storyapp.R
import com.storya.storyapp.administrador.MisFunciones

class AdaptadorComentario(
    val context: Context,
    val comentarioArrayList: ArrayList<ModeloComentario>
) : RecyclerView.Adapter<AdaptadorComentario.HolderComentario>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HolderComentario {
        val view = LayoutInflater.from(context).inflate(R.layout.item_comentario, parent, false)
        return HolderComentario(view)
    }

    override fun getItemCount(): Int {
        return comentarioArrayList.size
    }

    override fun onBindViewHolder(holder: HolderComentario, position: Int) {
        val modelo = comentarioArrayList[position]

        val comentario = modelo.comentario
        val uid = modelo.uid
        val tiempo = modelo.tiempo

        val fecha = MisFunciones.formatoTiempo(tiempo.toLong())

        // Asignar datos a las vistas
        holder.tvFechaC.text = fecha
        holder.tvComentarioC.text = comentario

        // Cargar información del usuario desde Firebase
        cargarInformacion(modelo, holder)

        holder.itemView.setOnClickListener {
            dialogEliminarCom(modelo, holder)
        }
    }

    private fun dialogEliminarCom(modelo: ModeloComentario, holder: AdaptadorComentario.HolderComentario) {
        val builder = AlertDialog.Builder(context)
        builder.setTitle("Eliminar comentario")
            .setMessage("¿Estás seguro(a) de eliminar el comentario?")
            .setPositiveButton("Eliminar") { d, e ->
                val idLibro = modelo.idLibro
                val idCom = modelo.id

                val ref = FirebaseDatabase.getInstance().getReference("Libros")
                ref.child(idLibro).child("Comentarios").child(idCom)
                    .removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Comentario eliminado",
                            Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {e->
                        Toast.makeText(context, "Fallo la eliminacion del comentario debido a ${e.message}",
                            Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar") { d, e ->
                d.dismiss()
            }
            .show()
    }


    private fun cargarInformacion(modelo: ModeloComentario, holder: HolderComentario) {
        val uid = modelo.uid

        val ref = FirebaseDatabase.getInstance().getReference("Usuarios")
        ref.child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val nombre = "${snapshot.child("nombres").value}"
                    val imagen = "${snapshot.child("imagen").value}"

                    holder.tvNombresC.text = nombre

                    try {
                        Glide.with(context)
                            .load(imagen)
                            .placeholder(R.drawable.ic_img_perfil)
                            .into(holder.ivImgPerfil)
                    } catch (e: Exception) {
                        //si no carga la imagen se muestra esta temporalmente
                        holder.ivImgPerfil.setImageResource(R.drawable.ic_img_perfil)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Manejo opcional del error
                }
            })
    }

    inner class HolderComentario(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivImgPerfil = itemView.findViewById<androidx.appcompat.widget.AppCompatImageView>(R.id.iv_img_perfil)
        val tvNombresC = itemView.findViewById<android.widget.TextView>(R.id.Tv_nombres_c)
        val tvFechaC = itemView.findViewById<android.widget.TextView>(R.id.Tv_fecha_c)
        val tvComentarioC = itemView.findViewById<android.widget.TextView>(R.id.Tv_comentario_c)
    }
}
