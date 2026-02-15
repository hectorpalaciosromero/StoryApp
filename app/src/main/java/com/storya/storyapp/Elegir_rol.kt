package com.storya.storyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.storya.storyapp.Cliente.Registro_Cliente
import com.storya.storyapp.administrador.Registrar_Admin
import com.storya.storyapp.databinding.ActivityElegirRolBinding

class Elegir_rol : AppCompatActivity() {
    private lateinit var binding : ActivityElegirRolBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityElegirRolBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.BtnRolAdministrador.setOnClickListener {
          // Toast.makeText(this, "Rol administrador", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this@Elegir_rol, Registrar_Admin::class.java))
        }

        binding.BtnRolCliente.setOnClickListener {
        startActivity(Intent(this@Elegir_rol, Registro_Cliente::class.java))
        }
    }
}
