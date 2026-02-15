package com.storya.storyapp.administrador

import android.content.pm.PackageManager
import android.Manifest
import androidx.core.content.ContextCompat
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage
import com.storya.storyapp.Modelos.ModeloCategoria
import com.storya.storyapp.databinding.ActivityAgregarPdfBinding

class Agregar_Pdf : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarPdfBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog
    private lateinit var categoriaArrayList: ArrayList<ModeloCategoria>
    private var pdfUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarPdfBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this).apply {
            setTitle("Espere por favor")
            setCanceledOnTouchOutside(false)
        }

        CargarCategorias()

        binding.IbRegresar.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        binding.AdjuntarPdfIb.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this@Agregar_Pdf,
                Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                ElegirPdf()
            }else{
                SolicitudPermisoAccederArchivos.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        binding.TvCategoriaLibro.setOnClickListener { SeleccionarCat() }
        binding.BtnSubirLibro.setOnClickListener { ValidarInformacion() }
    }

    private var titulo = ""
    private var descripcion = ""
    private var categoria = ""

    private fun ValidarInformacion() {
        titulo = binding.EtTituloLibro.text.toString().trim()
        descripcion = binding.EtDescripcionLibro.text.toString().trim()
        categoria = binding.TvCategoriaLibro.text.toString().trim()

        when {
            titulo.isEmpty() -> Toast.makeText(this, "Ingrese título", Toast.LENGTH_SHORT).show()
            descripcion.isEmpty() -> Toast.makeText(this, "Ingrese descripción", Toast.LENGTH_SHORT).show()
            categoria.isEmpty() -> Toast.makeText(this, "Seleccione categoría", Toast.LENGTH_SHORT).show()
            pdfUri == null -> Toast.makeText(this, "Adjunte un libro", Toast.LENGTH_SHORT).show()
            else -> SubirPdfStore()
        }
    }

    private fun SubirPdfStore() {
        progressDialog.setMessage("Subiendo PDF...")
        progressDialog.show()

        val tiempo = System.currentTimeMillis()
        val ruta_libro = "Libros/$tiempo"
        val storageReference = FirebaseStorage.getInstance().getReference(ruta_libro)
        storageReference.putFile(pdfUri!!)
            .addOnSuccessListener { tarea ->
                tarea.storage.downloadUrl.addOnSuccessListener { uri ->
                    SubirPdfDB(uri.toString(), tiempo)
                }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error al subir PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun SubirPdfDB(urlPdfSubido: String, tiempo: Long) {
        progressDialog.setMessage("Guardando en la base de datos...")

        val uid = firebaseAuth.uid ?: ""
        val hashMap = hashMapOf(
            "uid" to uid,
            "id" to "$tiempo",
            "titulo" to titulo,
            "descripcion" to descripcion,
            "categoria" to id_categoria,
            "url" to urlPdfSubido,
            "tiempo" to tiempo,
            "contadorVistas" to 0,
            "contadorDescargas" to 0
        )

        val ref = FirebaseDatabase.getInstance().getReference("Libros")
        ref.child("$tiempo").setValue(hashMap)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Libro subido con éxito", Toast.LENGTH_SHORT).show()
                binding.EtTituloLibro.text.clear()
                binding.EtDescripcionLibro.text.clear()
                binding.TvCategoriaLibro.text = ""
                pdfUri = null
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error al guardar en BD: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun CargarCategorias() {
        categoriaArrayList = ArrayList()
        val ref = FirebaseDatabase.getInstance().getReference("Categorias")
        ref.orderByChild("categoria")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    categoriaArrayList.clear()
                    for (ds in snapshot.children) {
                        val modelo = ds.getValue(ModeloCategoria::class.java)
                        if (modelo != null) categoriaArrayList.add(modelo)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private var id_categoria = ""
    private var titulo_categoria = ""

    private fun SeleccionarCat() {
        val categoriasArray = categoriaArrayList.map { it.categoria }.toTypedArray()

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Seleccionar Categoría")
            .setItems(categoriasArray) { _, which ->
                id_categoria = categoriaArrayList[which].id
                titulo_categoria = categoriaArrayList[which].categoria
                binding.TvCategoriaLibro.text = titulo_categoria
            }
            .show()
    }

    private fun ElegirPdf() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/pdf"
        pdfActivityRL.launch(intent)
    }

    private val pdfActivityRL = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == RESULT_OK) {
            pdfUri = resultado.data?.data
        } else {
            Toast.makeText(this, "Cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    private val SolicitudPermisoAccederArchivos =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {Permiso->
            if (Permiso){
                //Si el permiso fue consedido
                ElegirPdf()
            }else {
                //Si el permiso no fue consedido
                Toast.makeText(
                    this, "El permiso para acceder al gestor de archivos no ha sido concedido",
                    Toast.LENGTH_SHORT).show()

            }

        }

}
