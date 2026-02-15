package com.storya.storyapp

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.storya.storyapp.R
class Bienvenida : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bienvenida)
        firebaseAuth = FirebaseAuth.getInstance()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        verBienvenida()
    }

    private fun verBienvenida() {
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        object : CountDownTimer(3000, 30) {
            override fun onTick(millisUntilFinished: Long) {
                val progreso = ((3000 - millisUntilFinished) * 100 / 3000).toInt()
                progressBar.progress = progreso
            }

            override fun onFinish() {
                comprobarsesion()
            }
        }.start()
    }

    fun comprobarsesion() {
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser == null) {
            startActivity(Intent(this, Elegir_rol::class.java))
            finishAffinity()
        } else {
            val reference = FirebaseDatabase.getInstance().getReference("Usuarios")
            reference.child(firebaseUser.uid)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val rol = snapshot.child("rol").value?.toString()
                            if (rol == "admin") {
                                startActivity(Intent(this@Bienvenida, MainActivity::class.java))
                            } else {
                                // si el rol no es admin, lo mandas según corresponda
                                startActivity(Intent(this@Bienvenida, Elegir_rol::class.java))
                            }
                        } else {
                            // si el usuario fue borrado o no existe en la BD
                            firebaseAuth.signOut()
                            startActivity(Intent(this@Bienvenida, Elegir_rol::class.java))
                        }
                        finishAffinity()
                    }

                    override fun onCancelled(error: DatabaseError) {
                        firebaseAuth.signOut()
                        startActivity(Intent(this@Bienvenida, Elegir_rol::class.java))
                        finishAffinity()
                    }
                })
        }
    }

}
