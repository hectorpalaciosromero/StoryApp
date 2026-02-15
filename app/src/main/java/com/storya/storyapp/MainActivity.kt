package com.storya.storyapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.storya.storyapp.Fragmentos_Admin.Fragment_admin_dashboard
import com.storya.storyapp.Fragmentos_Admin.Fragment_admin_cuenta
import com.storya.storyapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth=FirebaseAuth.getInstance()
        comprobarsesion()

        VerFragmentoDashboard()

        binding.BottomNvAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_panel -> {
                    VerFragmentoDashboard()

                    // Respond to navigation item 1 click
                    true
                }
                R.id.menu_cuenta -> {
                    VerFragmentoCuenta()
                    // Respond to navigation item 2 click
                    true
                }
                    else -> {
                        false
                    }
            }
        }
    }

    private fun VerFragmentoDashboard(){
        val nombre_Titulo = "Dashboard"
        binding.TituloRlAdmin.text = nombre_Titulo

        val fragment = Fragment_admin_dashboard()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.FragmentsAdmin.id, fragment, "Fragment dashboard")
        fragmentTransaction.commit()

    }
    private fun VerFragmentoCuenta(){

        val nombre_Titulo = "Mi Cuenta"
        binding.TituloRlAdmin.text = nombre_Titulo

        val fragment = Fragment_admin_cuenta()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(binding.FragmentsAdmin.id, fragment, "Fragment Mi Cuenta")
        fragmentTransaction.commit()


    }

    private fun comprobarsesion() {
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, Elegir_rol::class.java))
            finishAffinity()
        }else{
            /*Toast.makeText(applicationContext, "BIENVENIDO(A) ${firebaseUser.email}",
                Toast.LENGTH_SHORT).show()*/

        }
        }
    }

