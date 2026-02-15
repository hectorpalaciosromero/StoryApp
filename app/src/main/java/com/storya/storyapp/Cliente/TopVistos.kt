package com.storya.storyapp.Cliente

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.storya.storyapp.R
import com.storya.storyapp.administrador.AdaptadorPdfAdmin
import com.storya.storyapp.Modelos.Modelopdf
import com.storya.storyapp.databinding.ActivityTopVistosBinding

class TopVistos : AppCompatActivity() {

    private lateinit var binding : ActivityTopVistosBinding
    private lateinit var pdfArrayList : ArrayList<Modelopdf>
    private lateinit var adaptadorPdfCliente: AdaptadorPdfCliente

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTopVistosBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        topVistos()

    }

    private fun topVistos() {
        pdfArrayList = ArrayList()
        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.orderByChild("contadorVistas").limitToLast(10)
            .addValueEventListener(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    pdfArrayList.clear()
                    for (ds in snapshot.children){
                        val modelo = ds.getValue(Modelopdf::class.java)
                        pdfArrayList.add(modelo!!)
                    }
                    adaptadorPdfCliente= AdaptadorPdfCliente(this@TopVistos, pdfArrayList)
                    binding.RvTopVistos.adapter = adaptadorPdfCliente
                }

                override fun onCancelled(p0: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })

    }
}