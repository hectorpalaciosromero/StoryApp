package com.storya.storyapp.administrador

import com.storya.storyapp.CustomProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.storya.storyapp.MainActivity
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityRegistrarAdminBinding
import kotlin.toString

class Registrar_Admin : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrarAdminBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var CustomProgressDialog: CustomProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Por favor espere")
        CustomProgressDialog.setCanceledOnTouchOutside(false)
        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.BtnRegistrarAdmin.setOnClickListener {
            validarinformacion()
        }

        binding.TxtTengoCuenta.setOnClickListener {
            startActivity(Intent(this, LoginAdmin::class.java))
        }
    }

    var nombre = ""
    var email = ""
    var password = ""
    var rpassword = ""

    private fun validarinformacion() {
        nombre = binding.EtNombresAdmin.text.toString().trim()
        email = binding.EtEmailAdmin.text.toString().trim()
        password = binding.EtPasswordAdmin.text.toString().trim()
        rpassword = binding.EtRPasswordAdmin.text.toString().trim()

        if (nombre.isEmpty()) {
            binding.EtNombresAdmin.error = "Ingrese su nombre"
            binding.EtNombresAdmin.requestFocus()

        } else if (email.isEmpty()) {
            binding.EtEmailAdmin.error = "Ingrese su email"
            binding.EtEmailAdmin.requestFocus()

        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.EtEmailAdmin.error = "Ingrese un email valido"
            binding.EtEmailAdmin.requestFocus()
        } else if (password.isEmpty()) {
            binding.EtPasswordAdmin.error = "Ingrese su contraseña"
            binding.EtPasswordAdmin.requestFocus()
        } else if (password.length < 6) {
            binding.EtPasswordAdmin.error = "La contraseña debe tener al menos 6 caracteres"
            binding.EtPasswordAdmin.requestFocus()
        } else if (rpassword.isEmpty()) {
            binding.EtRPasswordAdmin.error = "Repita su contraseña"
            binding.EtRPasswordAdmin.requestFocus()
        } else if (password != rpassword) {
            binding.EtRPasswordAdmin.error = "Las contraseñas no coinciden"
            binding.EtRPasswordAdmin.requestFocus()
        } else {
            crearCuentaAdmin(email, password)
        }

    }

    private fun crearCuentaAdmin(email: String, password: String) {
        CustomProgressDialog.setMessage("Creando cuenta en...")
        CustomProgressDialog.show()

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                agregarinfoBD()
            }
            .addOnFailureListener { e ->
                CustomProgressDialog.dismiss()
                Toast.makeText(
                    applicationContext,
                    "No se pudo crear la cuenta debido a ${e.message}",
                    Toast.LENGTH_SHORT
                )
                    .show()
            }


    }

    private fun agregarinfoBD() {
        CustomProgressDialog.setMessage("Guardando información...")
        val tiempo = System.currentTimeMillis()
        val uid = firebaseAuth.currentUser?.uid
        if (uid == null) {
            CustomProgressDialog.dismiss()
            Toast.makeText(
                applicationContext,
                "Error: usuario no autenticado",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val datos_admin: HashMap<String, Any?> = HashMap()
        datos_admin["uid"] = uid
        datos_admin["nombre"] = nombre
        datos_admin["email"] = email
        datos_admin["rol"] = "admin"
        datos_admin["tiempo_registro"] = tiempo
        datos_admin["imagen"] = ""

        val reference = FirebaseDatabase.getInstance().getReference("Usuarios")
        reference.child(uid)
            .setValue(datos_admin)
            .addOnSuccessListener {
                CustomProgressDialog.dismiss()
                Toast.makeText(applicationContext, "Cuenta creada", Toast.LENGTH_SHORT)
                    .show()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                CustomProgressDialog.dismiss()
                Toast.makeText(
                    applicationContext,
                    "No se pudo guardar la información debido a ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }


    }
}



