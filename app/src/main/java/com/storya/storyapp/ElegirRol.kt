package com.storya.storyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.storya.storyapp.cliente.RegistroCliente
import com.storya.storyapp.administrador.Registrar_Admin
import com.storya.storyapp.databinding.ActivityElegirRolBinding

class ElegirRol : AppCompatActivity() {
    private lateinit var binding : ActivityElegirRolBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityElegirRolBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.BtnRolAdministrador.setOnClickListener {
          // Toast.makeText(this, "Rol administrador", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@ElegirRol, Registrar_Admin::class.java))
        }

        binding.BtnRolCliente.setOnClickListener {
        startActivity(Intent(this@ElegirRol, RegistroCliente::class.java))
        }
    }
}
