package com.storya.storyapp.administrador

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.storya.storyapp.modelos.ModeloCategoria
import com.storya.storyapp.databinding.ActivityAgregarCategoriaBinding

class Agregar_Categoria : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarCategoriaBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var CustomProgressDialog: AlertDialog

    private var categoria = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarCategoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        CustomProgressDialog = AlertDialog.Builder(this)
            .setTitle("Espere por favor...")
            .setView(com.storya.storyapp.R.layout.dialog_progress)
            .setCancelable(false)
            .create()

        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.AgregarCategoriaBD.setOnClickListener {
            validarDatos()
        }
    }

    private fun validarDatos() {
        categoria = binding.EtCategoria.text.toString().trim()
        if (categoria.isEmpty()) {
            Toast.makeText(applicationContext, "Ingrese una categoría", Toast.LENGTH_SHORT).show()
        } else {
            agregarCategoriaBD()
        }
    }

    private fun agregarCategoriaBD() {
        CustomProgressDialog.setMessage("Agregando categoría...")
        CustomProgressDialog.show()

        val tiempo = System.currentTimeMillis().toString()

        // Crea el modelo con ID válido desde el inicio
        val modelo = ModeloCategoria(
            id = tiempo,
            categoria = categoria,
            tiempo = tiempo.toLong(),
            uid = firebaseAuth.uid ?: ""
        )

        val ref = FirebaseDatabase.getInstance().getReference("Categorias")
        ref.child(tiempo)
            .setValue(modelo)
            .addOnSuccessListener {
                CustomProgressDialog.dismiss()
                Toast.makeText(applicationContext, "Categoría agregada correctamente", Toast.LENGTH_SHORT).show()
                binding.EtCategoria.setText("")


                finish()
            }
            .addOnFailureListener { e ->
                CustomProgressDialog.dismiss()
                Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
