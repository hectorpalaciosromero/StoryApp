package com.storya.storyapp.cliente

import android.app.AlertDialog
import com.storya.storyapp.CustomProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.storya.storyapp.LeerLibro
import com.storya.storyapp.modelos.ModeloComentario
import com.storya.storyapp.R
import com.storya.storyapp.administrador.Constantes
import com.storya.storyapp.administrador.MisFunciones
import com.storya.storyapp.databinding.ActivityDetalleLibroClienteBinding
import com.storya.storyapp.databinding.DialogAgregarComentarioBinding
import java.io.FileOutputStream

class DetalleLibroCliente : AppCompatActivity() {
    private lateinit var binding: ActivityDetalleLibroClienteBinding
    private var idLibro = ""

    private var tituloLibro = ""
    private var urlLibro = ""

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var CustomProgressDialog: CustomProgressDialog
    private var esFavorito = false

    private lateinit var comentarioArrayList: ArrayList<ModeloComentario>
    private lateinit var adaptadorComentario: AdaptadorComentario

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetalleLibroClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        idLibro = intent.getStringExtra("idLibro")!!

        MisFunciones.incrementarVistas(idLibro)

        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Por favor espere")
        CustomProgressDialog.setCanceledOnTouchOutside(false)

        firebaseAuth = FirebaseAuth.getInstance()

        binding.IbRegresar.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.BtnLeerLibroC.setOnClickListener {
            val intent = Intent(this@DetalleLibroCliente, LeerLibro::class.java)
            intent.putExtra("idLibro", idLibro)
            startActivity(intent)
        }

        // Botón de descarga
        binding.BtnDescargarLibroC.setOnClickListener {
            checkPermissionAndDownload()
        }

        binding.BtnFavoritosLibroC.setOnClickListener {
            if (esFavorito) {
                MisFunciones.eliminarFavoritos(this@DetalleLibroCliente, idLibro)
            } else {
                agregarFavoritos()
            }
        }

        binding.IbAgregarComentario.setOnClickListener {
            dialogComentar()
        }

        comprobarFavorito()
        cargarDetalleLibro()
        ListarComentarios()
    }

    /** Verifica el permiso de almacenamiento (Android 11+) y descarga el libro */
    private fun checkPermissionAndDownload() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:" + applicationContext.packageName)
                startActivity(intent)
                Toast.makeText(
                    this,
                    "Activa el permiso de almacenamiento para continuar",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
        } else {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(
                    this,
                    "Permiso de almacenamiento no concedido",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }
        descargarLibro()
    }

    private fun ListarComentarios() {
        comentarioArrayList = ArrayList()

        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child(idLibro).child("Comentarios")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    comentarioArrayList.clear()
                    for (ds in snapshot.children) {
                        val modelo = ds.getValue(ModeloComentario::class.java)
                        if (modelo != null) comentarioArrayList.add(modelo)
                    }

                    // aseguramos que el RecyclerView tenga LayoutManager
                    if (binding.RvComentarios.layoutManager == null) {
                        binding.RvComentarios.layoutManager =
                            androidx.recyclerview.widget.LinearLayoutManager(this@DetalleLibroCliente)
                    }

                    // si el adaptador no está inicializado, lo creamos
                    if (!::adaptadorComentario.isInitialized) {
                        adaptadorComentario = AdaptadorComentario(
                            context = this@DetalleLibroCliente,
                            comentarioArrayList
                        )
                        binding.RvComentarios.adapter = adaptadorComentario
                    } else {
                        // si ya existe, actualizamos los datos
                        adaptadorComentario.notifyDataSetChanged()
                    }

                    // si no hay comentarios, mostramos un mensaje opcional
                    if (comentarioArrayList.isEmpty()) {
                        Toast.makeText(
                            this@DetalleLibroCliente,
                            "No hay comentarios aún",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@DetalleLibroCliente,
                        "Error al cargar comentarios: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }


    private var comentario = ""

    private fun dialogComentar() {
        val agregar_com_binding = DialogAgregarComentarioBinding.inflate(LayoutInflater.from(this))
        val builder = AlertDialog.Builder(this)
        builder.setView(agregar_com_binding.root)

        val alertDialog = builder.create()
        alertDialog.show()
        alertDialog.setCanceledOnTouchOutside(false)

        agregar_com_binding.IbCerrar.setOnClickListener {
            alertDialog.dismiss()
        }

        agregar_com_binding.BtnComentar.setOnClickListener {
            comentario = agregar_com_binding.EtAgregarComentario.text.toString().trim()
            if (comentario.isEmpty()) {
                Toast.makeText(applicationContext, "Agregar un comentario", Toast.LENGTH_SHORT)
            } else {
                alertDialog.dismiss()
                agregarComentario()
            }
        }
    }

    private fun comprobarFavorito() {
        val ref = FirebaseDatabase.getInstance().getReference("Usuarios")
        ref.child(firebaseAuth.uid!!).child("Favoritos").child(idLibro)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    esFavorito = snapshot.exists()
                    if (esFavorito) {
                        binding.BtnFavoritosLibroC.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            0,
                            R.drawable.ic_agregar_favorito,
                            0,
                            0
                        )
                        binding.BtnFavoritosLibroC.text = "Eliminar de favoritos"
                    } else {
                        binding.BtnFavoritosLibroC.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            0,
                            R.drawable.ic_no_favorito,
                            0,
                            0
                        )
                        binding.BtnFavoritosLibroC.text = "Agregar a favoritos"
                    }
                }

                override fun onCancelled(p0: DatabaseError) {}
            })
    }

    private fun agregarFavoritos() {
        val tiempo = System.currentTimeMillis()
        val hashMap = HashMap<String, Any>()
        hashMap["id"] = idLibro
        hashMap["tiempo"] = tiempo

        val ref = FirebaseDatabase.getInstance().getReference("Usuarios")
        ref.child(firebaseAuth.uid!!).child("Favoritos").child(idLibro)
            .setValue(hashMap)
            .addOnSuccessListener {
                Toast.makeText(applicationContext, "Libro añadido a favoritos", Toast.LENGTH_SHORT)
                    .show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    applicationContext,
                    "No se agrego a favoritos debido a ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    /** Descarga desde Firebase Storage */
    private fun descargarLibro() {
        CustomProgressDialog.setMessage("Descargando libro...")
        CustomProgressDialog.show()

        val storage = FirebaseStorage.getInstance().getReferenceFromUrl(urlLibro)
        storage.getBytes(Constantes.Maximo_bytes_pdf)
            .addOnSuccessListener { bytes ->
                guardarLibroDisp(bytes)
            }
            .addOnFailureListener { e ->
                CustomProgressDialog.dismiss()
                Toast.makeText(applicationContext, "${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /** Guarda el archivo descargado */
    private fun guardarLibroDisp(bytes: ByteArray) {
        val nombreLibro_extension = "$tituloLibro" + System.currentTimeMillis() + ".pdf"
        try {
            val carpeta =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            carpeta.mkdirs()

            val archivo_ruta = carpeta.path + "/" + nombreLibro_extension
            val out = FileOutputStream(archivo_ruta)
            out.write(bytes)
            out.close()

            Toast.makeText(
                applicationContext,
                "Libro guardado con éxito en Descargas",
                Toast.LENGTH_SHORT
            ).show()
            CustomProgressDialog.dismiss()
            incrementarNumeroDesc()
        } catch (e: Exception) {
            Toast.makeText(applicationContext, "${e.message}", Toast.LENGTH_SHORT).show()
            CustomProgressDialog.dismiss()
        }
    }

    private fun cargarDetalleLibro() {
        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child(idLibro)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val categoria = "${snapshot.child("categoria").value}"
                    val contadorDescargas = "${snapshot.child("contadorDescargas").value}"
                    val contadorVistas = "${snapshot.child("contadorVistas").value}"
                    val descripcion = "${snapshot.child("descripcion").value}"
                    val tiempo = "${snapshot.child("tiempo").value}"
                    tituloLibro = "${snapshot.child("titulo").value}"
                    urlLibro = "${snapshot.child("url").value}"

                    val fecha = MisFunciones.formatoTiempo(tiempo.toLong())

                    MisFunciones.CargarCategoria(categoria, binding.categoriaD)
                    MisFunciones.cargarPdfUrl(
                        "$urlLibro",
                        "$tituloLibro",
                        binding.VisualizadorPDF,
                        binding.progressBar,
                        binding.paginasD
                    )
                    MisFunciones.CargarTamanioPdf("$urlLibro", "$tituloLibro", binding.tamanioD)

                    binding.tituloLibroD.text = tituloLibro
                    binding.descripcionD.text = descripcion
                    binding.vistasD.text = contadorVistas
                    binding.descargasD.text = contadorDescargas
                    binding.fechaD.text = fecha
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun incrementarNumeroDesc() {
        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child(idLibro)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var contDescarActual = "${snapshot.child("contadorDescargas").value}"
                    if (contDescarActual == "" || contDescarActual == "null") {
                        contDescarActual = "0"
                    }

                    val nuevaDes = contDescarActual.toLong() + 1

                    val hashMap = HashMap<String, Any>()
                    hashMap["contadorDescargas"] = nuevaDes

                    val BDRef = FirebaseDatabase.getInstance().getReference("Libros")
                    BDRef.child(idLibro)
                        .updateChildren(hashMap)
                }

                override fun onCancelled(p0: DatabaseError) {}
            })
    }

    private fun agregarComentario() {
        CustomProgressDialog.setMessage("Agregando Comentario")
        CustomProgressDialog.show()

        val tiempo = "${System.currentTimeMillis()}"
        val uidUsuario = firebaseAuth.uid!!

        // Primero obtenemos el nombre del usuario desde la rama "Usuarios"
        val refUsuario = FirebaseDatabase.getInstance().getReference("Usuarios")
        refUsuario.child(uidUsuario)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val nombreUsuario = snapshot.child("nombres").value?.toString() ?: "Anónimo"

                    // Creamos el comentario con el nombre incluido
                    val hashMap = HashMap<String, Any>()
                    hashMap["id"] = tiempo
                    hashMap["idLibro"] = idLibro
                    hashMap["tiempo"] = tiempo
                    hashMap["comentario"] = comentario
                    hashMap["uid"] = uidUsuario
                    hashMap["nombreUsuario"] = nombreUsuario

                    // Guardamos el comentario dentro del libro
                    val ref = FirebaseDatabase.getInstance().getReference("Libros")
                    ref.child(idLibro).child("Comentarios").child(tiempo)
                        .setValue(hashMap)
                        .addOnSuccessListener {
                            CustomProgressDialog.dismiss()
                            Toast.makeText(
                                applicationContext,
                                "Comentario agregado exitosamente",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .addOnFailureListener { e ->
                            CustomProgressDialog.dismiss()
                            Toast.makeText(
                                applicationContext,
                                "Error: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                    CustomProgressDialog.dismiss()
                    Toast.makeText(
                        applicationContext,
                        "Error al obtener nombre del usuario: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

}
