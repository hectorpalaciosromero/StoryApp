package com.storya.storyapp.administrador

import com.storya.storyapp.CustomProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentDialog
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.storya.storyapp.MainActivity
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityLoginAdminBinding

class LoginAdmin : AppCompatActivity() {

private lateinit var binding : ActivityLoginAdminBinding
private lateinit var firebaseAuth : FirebaseAuth
private lateinit var  CustomProgressDialog: CustomProgressDialog
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginAdminBinding.inflate(layoutInflater)
        setContentView(binding.root) // seaccede a los identificadores del diseno

        firebaseAuth  = FirebaseAuth.getInstance()
        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Espere por favor")
        CustomProgressDialog.setCanceledOnTouchOutside(false)

        binding.BtnLoginAdmin.setOnClickListener{
            ValidarInformacion()
        }
        binding.IbRegresar.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()

        }


    }
    private var email = ""
    private var password = ""

    private fun ValidarInformacion()
    {
        email = binding.EtEmailAdmin.text.toString().trim()
        password = binding.EtPasswordAdmin.text.toString().trim()

        if (binding.EtEmailAdmin.text.isEmpty()) {
            Toast.makeText(this, "Ingresa el correo", Toast.LENGTH_SHORT).show()
            binding.EtEmailAdmin.requestFocus()
        }

        else if(!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            binding.EtEmailAdmin.error = "Correo inválido"
            binding.EtEmailAdmin.requestFocus()
        }
        else if(password.isEmpty()){
            binding.EtPasswordAdmin.error = "Ingrese la contraseña"
            binding.EtPasswordAdmin.requestFocus()
        }
        else{
            LoginAdmin()
        }


    }
    private fun LoginAdmin() {
        CustomProgressDialog.setMessage("Iniciando sesión")
        CustomProgressDialog.show()
        firebaseAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                CustomProgressDialog.dismiss()
                startActivity(Intent(this@LoginAdmin, MainActivity::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e->
                CustomProgressDialog.dismiss()
                Toast.makeText(this,"No se pudo iniciar sesión debido a ${e.message}",
                    Toast.LENGTH_SHORT).show()
            }
    }
}