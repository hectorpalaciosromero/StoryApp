package com.storya.storyapp.cliente

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.*
import com.storya.storyapp.modelos.Modelopdf
import com.storya.storyapp.databinding.ActivityListaPdfClienteBinding

class ListaPdfCliente : AppCompatActivity() {

    private lateinit var binding: ActivityListaPdfClienteBinding

    private var idCategoria = ""
    private var tituloCategoria = ""

    private lateinit var pdfArrayList: ArrayList<Modelopdf>
    private lateinit var adaptadorPdfCliente: AdaptadorPdfCliente

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListaPdfClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtener datos del intent
        val intent = intent
        idCategoria = intent.getStringExtra("idCategoriaId") ?: ""
        tituloCategoria = intent.getStringExtra("tituloCategoria") ?: ""

        // Mostrar el título de la categoría
        binding.TxtCategoriaLibro.text = tituloCategoria

        // Botón de regresar
        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Cargar libros de la categoría seleccionada
        cargarLibros()

        binding.EtBuscarLibroCliente.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {

            }

            override fun onTextChanged( libro: CharSequence?, start: Int,  before: Int, count: Int
            ) {
                try {
                    adaptadorPdfCliente.filter?.filter(libro)
                }catch (e: Exception){

                }
            }
        })
    }

    private fun cargarLibros() {
        pdfArrayList = ArrayList()
        val ref = FirebaseDatabase.getInstance().getReference("Libros")

        ref.orderByChild("categoria").equalTo(idCategoria)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    pdfArrayList.clear()
                    for (ds in snapshot.children) {
                        val modelo = ds.getValue(Modelopdf::class.java)
                        if (modelo != null) {
                            pdfArrayList.add(modelo)
                        }
                    }
                    adaptadorPdfCliente = AdaptadorPdfCliente(this@ListaPdfCliente, pdfArrayList)
                    binding.RvLibrosCliente.adapter = adaptadorPdfCliente
                }

                override fun onCancelled(error: DatabaseError) {
                    // Puedes manejar el error si lo deseas
                }
            })
    }
}
