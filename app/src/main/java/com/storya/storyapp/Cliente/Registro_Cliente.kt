package com.storya.storyapp.Cliente

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.storya.storyapp.MainActivity
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityRegistroClienteBinding
import com.storya.storyapp.Cliente.MainActivityCliente

class Registro_Cliente : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge() // debe ir antes del setContentView
        binding = ActivityRegistroClienteBinding.inflate(layoutInflater)
        setContentView(binding.root) // solo se usa una vez

        firebaseAuth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this)
        progressDialog.setTitle("Espere por favor")
        progressDialog.setCanceledOnTouchOutside(false)

        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.BtnRegistrarCl.setOnClickListener {
            validarinformacion()
        }

        binding.TxtTengoCuenta.setOnClickListener {
            startActivity(Intent(this@Registro_Cliente, Login_Cliente ::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    var nombres = ""
    var edad = ""
    var email = ""
    var password = ""
    var r_password = ""

    private fun validarinformacion() {
        nombres = binding.EtNombresCl.text.toString().trim()
        edad = binding.EtEdadCl.text.toString().trim()
        email = binding.EtEmailCl.text.toString().trim()
        password = binding.EtPasswordCl.text.toString()
        r_password = binding.EtRPasswordCl.text.toString()

        if (nombres.isEmpty()) {
            binding.EtNombresCl.error = "Ingrese su nombre"
            binding.EtNombresCl.requestFocus()
        } else if (edad.isEmpty()) {
            binding.EtEdadCl.error = "Ingrese su edad"
            binding.EtEdadCl.requestFocus()
        } else if (email.isEmpty()) {
            binding.EtEmailCl.error = "Ingrese su email"
            binding.EtEmailCl.requestFocus()
        } else if (password.length < 6) {
            binding.EtPasswordCl.error = "La contraseña debe tener al menos 6 caracteres"
            binding.EtPasswordCl.requestFocus()
        } else if (r_password != password) {
            binding.EtRPasswordCl.error = "Repita su contraseña"
            binding.EtRPasswordCl.requestFocus()
        } else {
            crearCuentCliente(email, password)
        }
    }

    private fun crearCuentCliente(email: String, password: String) {
        progressDialog.setMessage("Creando cuenta en...")
        progressDialog.show()

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                agregarinfoBD()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(
                    applicationContext,
                    "Ha fallado el registro del cliente debido a ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun agregarinfoBD() {
        progressDialog.setMessage("Guardando información...")
        val tiempo = System.currentTimeMillis()
        val uid = firebaseAuth.uid!!
        val datos_cliente: HashMap<String, Any?> = HashMap()

        datos_cliente["uid"] = uid
        datos_cliente["nombres"] = nombres
        datos_cliente["edad"] = edad
        datos_cliente["email"] = email
        datos_cliente["rol"] = "cliente"
        datos_cliente["tiempo_registro"] = tiempo
        datos_cliente["imagen"] = ""

        val reference = FirebaseDatabase.getInstance().getReference("Usuarios")
        reference.child(uid)
            .setValue(datos_cliente)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(applicationContext, "Cuenta creada", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivityCliente::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(
                    applicationContext,
                    "Ha fallado el registro del cliente debido a ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
