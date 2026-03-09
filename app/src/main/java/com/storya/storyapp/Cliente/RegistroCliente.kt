package com.storya.storyapp.cliente

import com.storya.storyapp.CustomProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.storya.storyapp.viewmodels.AuthViewModel
import com.storya.storyapp.utils.Resource
import kotlinx.coroutines.launch
import com.storya.storyapp.MainActivity
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityRegistroClienteBinding
import com.storya.storyapp.cliente.MainActivityCliente

class RegistroCliente : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var CustomProgressDialog: CustomProgressDialog
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge() // debe ir antes del setContentView
        binding = ActivityRegistroClienteBinding.inflate(layoutInflater)
        setContentView(binding.root) // solo se usa una vez

        firebaseAuth = FirebaseAuth.getInstance()
        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Espere por favor")
        CustomProgressDialog.setCanceledOnTouchOutside(false)

        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.BtnRegistrarCl.setOnClickListener {
            validarinformacion()
        }

        binding.TxtTengoCuenta.setOnClickListener {
            startActivity(Intent(this@RegistroCliente, LoginCliente ::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        observarEstadoRegistro()
    }

    private fun observarEstadoRegistro() {
        lifecycleScope.launch {
            authViewModel.registroState.collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        CustomProgressDialog.setMessage("Creando cuenta...")
                        CustomProgressDialog.show()
                    }
                    is Resource.Success -> {
                        CustomProgressDialog.dismiss()
                        authViewModel.resetStates()
                        Toast.makeText(applicationContext, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@RegistroCliente, MainActivityCliente::class.java))
                        finishAffinity()
                    }
                    is Resource.Error -> {
                        CustomProgressDialog.dismiss()
                        Toast.makeText(applicationContext, result.message, Toast.LENGTH_SHORT).show()
                    }
                    null -> Unit
                }
            }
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
        authViewModel.registroCliente(email, password, nombres, edad)
    }
}
