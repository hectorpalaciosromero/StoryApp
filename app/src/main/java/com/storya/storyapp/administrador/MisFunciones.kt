package com.storya.storyapp.administrador

import android.app.Application
import android.text.format.DateFormat
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import com.github.barteksc.pdfviewer.PDFView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import java.util.Calendar
import java.util.Locale
import com.storya.storyapp.CustomProgressDialog
import android.content.Context
import android.widget.Toast
import android.util.Log
import com.google.firebase.auth.FirebaseAuth

class MisFunciones : Application() {
    override fun onCreate() {
        super.onCreate()
    }

    companion object{
        fun formatoTiempo (tiempo : Long) : String{
            val cal = Calendar.getInstance(Locale.ENGLISH)
            cal.timeInMillis = tiempo
            //dd//MM/yyyy
            return DateFormat.format("dd/MM/yyyy", cal).toString()

        }

        fun CargarTamanioPdf (pdfUrl : String, pdfTitulo: String, tamanio : TextView){
            val ref = FirebaseStorage.getInstance().getReferenceFromUrl(pdfUrl)
            ref.metadata
                .addOnSuccessListener { metadata ->
                    val bytes = metadata.sizeBytes.toDouble()

                    val KB = bytes / 1024
                    val MB = KB / 1024

                    if (MB> 1){
                        tamanio.text = "${String.format("%.2f", MB)}MB"

                    }
                    else if (KB >= 1){
                        tamanio.text = "${String.format("%.2f", KB)}KB"
                    }
                    else{
                        tamanio.text = "${String.format("%.2f", bytes)}Bytes"
                    }


                }
                .addOnFailureListener { e->
                    Log.e("FirebaseStorage", "Fallo obteniendo tamaño: ${e.message}")
                    tamanio.text = "Error"
                }
        }

        fun cargarPdfUrl(pdfUrl : String, pdfTitulo : String, pdfView : PDFView, progressBar: ProgressBar, paginaTv : TextView?){
            val ref = FirebaseStorage.getInstance().getReferenceFromUrl(pdfUrl)
            ref.getBytes(Constantes.Maximo_bytes_pdf)
                .addOnSuccessListener { bytes ->
                    pdfView.fromBytes(bytes)
                        .pages(0)
                        .spacing(0)
                        .swipeHorizontal(false)
                        .enableSwipe(false)
                        .onError { t->
                            progressBar.visibility = View.INVISIBLE
                        }
                        .onPageError { page, pageCount ->
                            progressBar.visibility = View.INVISIBLE
                        }
                        .onLoad { Pagina ->
                            progressBar.visibility = View.INVISIBLE
                            if(paginaTv != null){
                                paginaTv.text = "$Pagina"
                            }
                        }
                        .load()

                }
                .addOnFailureListener { e ->
                    Log.e("FirebaseStorage", "Fallo obteniendo bytes del PDF: ${e.message}")
                    // Si falla la descarga desde Firebase, ocultamos la barra
                    progressBar.visibility = View.INVISIBLE
                }
        }

        fun CargarCategoria(categoriaId: String, categoriaTv: TextView){
            val ref = FirebaseDatabase.getInstance().getReference("Categorias")
            ref.child(categoriaId)
                .addListenerForSingleValueEvent(object : ValueEventListener{
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val categoria = snapshot.child("categoria").getValue(String::class.java)
                        categoriaTv.text = categoria ?: "Sin categoría"
                    }

                    override fun onCancelled(error: DatabaseError) {
                        categoriaTv.text = "Error"
                    }
                })
        }

        fun EliminarLibro(context: Context, idLibro: String, urlLibro: String, tituloLibro: String){
            val CustomProgressDialog = CustomProgressDialog(context)
            CustomProgressDialog.setTitle("Espere por favor")
            CustomProgressDialog.setMessage("Eliminando $tituloLibro")
            CustomProgressDialog.setCanceledOnTouchOutside(false)
            CustomProgressDialog.show()

            val storageReference = FirebaseStorage.getInstance().getReferenceFromUrl(urlLibro)
            storageReference.delete()
                .addOnSuccessListener {
                    val ref = FirebaseDatabase.getInstance().getReference("Libros")
                    ref.child(idLibro)
                        .removeValue()
                        .addOnSuccessListener {
                            CustomProgressDialog.dismiss()
                            Toast.makeText(context, "El libro se ha eliminado correctamente", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {e->
                            CustomProgressDialog.dismiss()
                            Toast.makeText(context, "Fallo la eliminacion debido a ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
                .addOnFailureListener{e->
                    CustomProgressDialog.dismiss()
                    Toast.makeText(context, "Fallo la eliminacion debido a ${e.message}", Toast.LENGTH_SHORT).show()

                }

        }

        fun incrementarVistas(idLibro : String){
            val ref = FirebaseDatabase.getInstance().getReference("Libros")
            ref.child(idLibro)
                .addListenerForSingleValueEvent(object : ValueEventListener{
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var vistasActuales = "${snapshot.child("contadorVistas").value}"
                        if (vistasActuales == "" || vistasActuales == "null"){
                            vistasActuales = "0"
                        }
                        val nuevaVista = vistasActuales.toLong() + 1

                        val hashMap = HashMap<String, Any> ()
                        hashMap["contadorVistas"] = nuevaVista

                        val BDRef = FirebaseDatabase.getInstance().getReference("Libros")
                        BDRef.child(idLibro)
                            .updateChildren(hashMap)

                    }

                    override fun onCancelled(p0: DatabaseError) {
                        TODO("Not yet implemented")
                    }
                })
        }

        fun eliminarFavoritos(context: Context, idLibro: String){
            val firebaseAuth = FirebaseAuth.getInstance()
            val ref = FirebaseDatabase.getInstance().getReference("Usuarios")
            ref.child(firebaseAuth.uid!!).child("Favoritos").child(idLibro)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(context, "Se eliminó de favoritos", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {e->
                    Toast.makeText(context, "No se eliminó de favoritos debido a  " + "${e.message}", Toast.LENGTH_SHORT).show()

                }
        }
    }


}