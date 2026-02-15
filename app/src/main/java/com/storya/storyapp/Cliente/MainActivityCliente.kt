package com.storya.storyapp.Cliente

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.storya.storyapp.Elegir_rol
import com.storya.storyapp.Fragmentos_Cliente.Fragment_cliente_cuenta
import com.storya.storyapp.Fragmentos_Cliente.Fragment_cliente_dashboard
import com.storya.storyapp.Fragmentos_Cliente.Fragment_cliente_favoritos
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityMainClienteBinding

class MainActivityCliente : AppCompatActivity() {

    private lateinit var binding: ActivityMainClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflar el layout con view binding
        binding = ActivityMainClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Activar compatibilidad con los bordes
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Firebase auth
        firebaseAuth = FirebaseAuth.getInstance()
        comprobarSesion()

        // Mostrar el primer fragmento (Dashboard)
        verFragmentoDashboad()

        // Configurar BottomNavigation
        binding.BottomNavCliente.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.Menu_dashboard_cl -> {
                    verFragmentoDashboad()
                    true
                }
                R.id.Menu_favoritos_cl -> {
                    verFragmentoFavoritos()
                    true
                }
                R.id.Menu_cuenta_cl -> {
                    verFragmentoCuenta()
                    true
                }
                else -> false
            }
        }
    }

    private fun comprobarSesion() {
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, Elegir_rol::class.java))
            finishAffinity()
        } else {
            Toast.makeText(
                applicationContext,
                "BIENVENIDO, ${firebaseUser.email}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun verFragmentoDashboad() {
        val nombre_titulo = "Dashboard"
        binding.TituloRLCliente.text = nombre_titulo
        val fragment = Fragment_cliente_dashboard()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentsCliente.id, fragment, "Fragment dashboard")
        fragmentTransaction.commit()
    }

    private fun verFragmentoFavoritos() {
        val nombre_titulo = "Favoritos"
        binding.TituloRLCliente.text = nombre_titulo
        val fragment = Fragment_cliente_favoritos()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentsCliente.id, fragment, "Fragment favorito")
        fragmentTransaction.commit()
    }

    private fun verFragmentoCuenta() {
        val nombre_titulo = "Cuenta"
        binding.TituloRLCliente.text = nombre_titulo
        val fragment = Fragment_cliente_cuenta()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.fragmentsCliente.id, fragment, "Fragment cuenta")
        fragmentTransaction.commit()
    }
}
