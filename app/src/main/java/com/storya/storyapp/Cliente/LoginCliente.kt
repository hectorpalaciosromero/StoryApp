package com.storya.storyapp.cliente

import com.storya.storyapp.CustomProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.storya.storyapp.viewmodels.AuthViewModel
import com.storya.storyapp.utils.Resource
import kotlinx.coroutines.launch
import com.storya.storyapp.R
import com.storya.storyapp.databinding.ActivityLoginClienteBinding

class LoginCliente : AppCompatActivity() {

    private lateinit var binding: ActivityLoginClienteBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var CustomProgressDialog: CustomProgressDialog
    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private val authViewModel: AuthViewModel by viewModels()

    private var email = ""
    private var password = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginClienteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()

        CustomProgressDialog = CustomProgressDialog(this)
        CustomProgressDialog.setTitle("Espere por favor")
        CustomProgressDialog.setCanceledOnTouchOutside(false)

        // Configurar Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        // Botón regresar
        binding.IbRegresar.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Login con email/contraseña
        binding.BtnLoginCliente.setOnClickListener {
            validarInformacion()
        }

        // Login con Google
        binding.BtnLoginGoole.setOnClickListener {
            iniciarSesionGoogle()
        }

        observarEstadoLogin()
    }

    private fun observarEstadoLogin() {
        lifecycleScope.launch {
            authViewModel.loginState.collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        CustomProgressDialog.setMessage("Iniciando sesión...")
                        CustomProgressDialog.show()
                    }
                    is Resource.Success -> {
                        CustomProgressDialog.dismiss()
                        authViewModel.resetStates()
                        startActivity(Intent(this@LoginCliente, MainActivityCliente::class.java))
                        finishAffinity()
                    }
                    is Resource.Error -> {
                        CustomProgressDialog.dismiss()
                        Toast.makeText(this@LoginCliente, result.message, Toast.LENGTH_SHORT).show()
                    }
                    null -> Unit
                }
            }
        }
    }

    //  Iniciar sesión con Google
    private fun iniciarSesionGoogle() {
        val signInIntent = mGoogleSignInClient.signInIntent
        googleSignInARL.launch(signInIntent)
    }

    //  Resultado del Intent de Google
    private val googleSignInARL = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val cuenta = task.getResult(ApiException::class.java)
                autenticarGoogleFirebase(cuenta.idToken!!)
            } catch (e: Exception) {
                Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(applicationContext, "Cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    // Autenticar en Firebase con Google
    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener {
                startActivity(Intent(this, MainActivityCliente::class.java))
                finishAffinity()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }


    private fun autenticarGoogleFirebase(idToken: String?) {
        val credencial = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credencial)
            .addOnSuccessListener { authResult ->
                if (authResult.additionalUserInfo!!.isNewUser) {
                    GuardarInformacionDB()
                } else {
                    startActivity(Intent(this, MainActivityCliente::class.java))
                    finishAffinity()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun GuardarInformacionDB() {
        CustomProgressDialog.setMessage("Se esta Registrando su informacion")
        CustomProgressDialog.show()

        val uiGoogle = firebaseAuth.currentUser!!.uid
        val emailGoogle = firebaseAuth.currentUser!!.email
        val nombreGoogle = firebaseAuth.currentUser!!.displayName
        val nombre_usuario_google = nombreGoogle.toString()
        val tiempo = System.currentTimeMillis()

        val datos_cliente: HashMap<String, Any?> = HashMap()
        datos_cliente["uid"] = uiGoogle
        datos_cliente["nombre"] = nombre_usuario_google
        datos_cliente["email"] = emailGoogle
        datos_cliente["edad"] = ""
        datos_cliente["tiempo_registro"] = tiempo
        datos_cliente["imagen"] = ""
        datos_cliente["rol"] = "cliente"

        val reference = FirebaseDatabase.getInstance().getReference("Usuarios")
        reference.child(uiGoogle)
            .setValue(datos_cliente)
            .addOnSuccessListener {
                CustomProgressDialog.dismiss()
                startActivity(Intent(this, MainActivityCliente::class.java))
                Toast.makeText(
                    applicationContext,
                    "Se ha registrado correctamente",
                    Toast.LENGTH_SHORT
                ).show()
                finishAffinity()
            }
            .addOnFailureListener { e ->
                Toast.makeText(applicationContext, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Validar email y contraseña
    private fun validarInformacion() {
        email = binding.EtEmailCl.text.toString().trim()
        password = binding.EtPasswordCl.text.toString().trim()

        when {
            email.isEmpty() -> {
                binding.EtEmailCl.error = "Ingrese su email"
                binding.EtEmailCl.requestFocus()
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.EtEmailCl.error = "Ingrese un email válido"
                binding.EtEmailCl.requestFocus()
            }
            password.isEmpty() -> {
                binding.EtPasswordCl.error = "Ingrese su contraseña"
                binding.EtPasswordCl.requestFocus()
            }
            else -> {
                loginCliente()
            }
        }
    }

    // Login con email y password
    private fun loginCliente() {
        authViewModel.loginCliente(email, password)
    }
}
