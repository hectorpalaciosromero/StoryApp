package com.storya.storyapp.administrador

import com.storya.storyapp.CustomProgressDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.storya.storyapp.databinding.ActivityActualizarLibroBinding

class ActualizarLibro : AppCompatActivity() {

    private lateinit var binding : ActivityActualizarLibroBinding

    private var idLibro = ""

    private lateinit var CustomProgressDialog: CustomProgressDialog


    private lateinit var catTituloArrayList : ArrayList<String>

    private lateinit var catIdArrayList : ArrayList<String>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActualizarLibroBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        idLibro = intent.getStringExtra("idLibro")!!

        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Espere por favor")
        CustomProgressDialog.setCanceledOnTouchOutside(false)


        cargarCategorias()
        cargarInformacion()

        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.TvCategoriaLibro.setOnClickListener {
            dialogCategoria()
        }

        binding.BtnActualizarLibro.setOnClickListener {  }
        validarInformacion()
    }

    private fun cargarInformacion() {
        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child(idLibro)
            .addListenerForSingleValueEvent(object : ValueEventListener{
                override fun onDataChange(snapshot: DataSnapshot) {
                    //obtener la informacion en tiempo real del libro seleccionado
                    val titulo = snapshot.child("titulo").value.toString()
                    val descripcion = snapshot.child("descripcion").value.toString()
                    val categoria = snapshot.child("categoria").value.toString()

                    //seteamos en las vistas
                    binding.EtTituloLibro.setText(titulo)
                    binding.EtDescripcionLibro.setText(descripcion)

                    val refCategoria = FirebaseDatabase.getInstance().getReference("Categorias")
                    refCategoria.child(id_seleccionado)
                        .addListenerForSingleValueEvent(object : ValueEventListener{
                            override fun onDataChange(snapshot: DataSnapshot) {
                                //Obtener la categoria
                                val categoria = snapshot.child("categoria").value
                                //Seteamos en el TextView
                                binding.TvCategoriaLibro.text = categoria.toString()


                            }

                            override fun onCancelled(p0: DatabaseError) {
                                TODO("Not yet implemented")
                            }
                        })

                }

                override fun onCancelled(p0: DatabaseError) {
                    TODO("Not yet implemented")
                }
            })
    }


    private var titulo = ""
    private var descripcion = ""
    private fun validarInformacion() {
        //obtener los datos ingresados
        titulo = binding.EtTituloLibro.text.toString().trim()
        descripcion = binding.EtDescripcionLibro.text.toString().trim()

        if(titulo.isEmpty()){
            Toast.makeText(this, "Ingrese titulo", Toast.LENGTH_SHORT).show()
        }
        else if (descripcion.isEmpty()){
            Toast.makeText(this, "Ingrese descripcion", Toast.LENGTH_SHORT).show()
        }
        else if (id_seleccionado.isEmpty()){
            Toast.makeText(this, "Seleccione una categoria", Toast.LENGTH_SHORT).show()
        }
        else{
            actualizarInformacion()

        }

    }

    private fun actualizarInformacion() {
        CustomProgressDialog.setMessage("Actualizando libro")
        CustomProgressDialog.show()

        val hashMap = HashMap<String, Any>()
        hashMap["titulo"] = "$titulo"
        hashMap["descripcion"] = "$descripcion"
        hashMap["categoria"] = "$id_seleccionado"

        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child(idLibro)
            .updateChildren(hashMap)
            .addOnSuccessListener {
                CustomProgressDialog.dismiss()
                Toast.makeText(this, "La actualización fue exitosa", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                CustomProgressDialog.dismiss()
                Toast.makeText(this, "La actualización falló debido a ${e.message}", Toast.LENGTH_SHORT).show()

            }

    }

    private var id_seleccionado = ""
    private var titulo_seleccionado = ""
    private fun dialogCategoria() {
        val categoriaArray = arrayOfNulls<String>(catTituloArrayList.size)
        for (i in catTituloArrayList.indices) {
            categoriaArray[i] = catTituloArrayList[i]
        }

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Seleccione una categoria")
            .setItems(categoriaArray){dialog, posicion ->
                id_seleccionado = catIdArrayList[posicion]
                titulo_seleccionado = catTituloArrayList[posicion]

                binding.TvCategoriaLibro.text = titulo_seleccionado

            }
    }

    private fun cargarCategorias() {
        catTituloArrayList = ArrayList()
        catIdArrayList = ArrayList()

        val ref = FirebaseDatabase.getInstance().getReference("Categorias")
        ref.addListenerForSingleValueEvent(object : ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                catTituloArrayList.clear()
                catIdArrayList.clear()

                for (ds in snapshot.children) {
                    val id = "" + ds.child("id").value
                    val categoria = "" + ds.child("categoria").value

                    catTituloArrayList.add(categoria)
                    catIdArrayList.add(id)


                }
            }

            override fun onCancelled(p0: DatabaseError) {

            }
        })
    }
}