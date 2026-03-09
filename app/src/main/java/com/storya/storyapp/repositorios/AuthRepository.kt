package com.storya.storyapp.repositorios

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.storya.storyapp.utils.Resource
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()

    suspend fun loginCliente(email: String, clave: String): Resource<Boolean> {
        return try {
            firebaseAuth.signInWithEmailAndPassword(email, clave).await()
            Resource.Success(true)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ocurrió un error al iniciar sesión")
        }
    }

    suspend fun registroCliente(email: String, clave: String, nombres: String, edad: String): Resource<Boolean> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, clave).await()
            val uid = authResult.user?.uid ?: throw Exception("Error al obtener UID del usuario")

            val tiempo = System.currentTimeMillis()
            val datosCliente: HashMap<String, Any?> = HashMap()
            datosCliente["uid"] = uid
            datosCliente["nombres"] = nombres
            datosCliente["edad"] = edad
            datosCliente["email"] = email
            datosCliente["rol"] = "cliente"
            datosCliente["tiempo_registro"] = tiempo
            datosCliente["imagen"] = ""

            database.getReference("Usuarios").child(uid).setValue(datosCliente).await()
            Resource.Success(true)
        } catch (e: Exception) {
             Resource.Error(e.message ?: "Error desconocido durante el registro")
        }
    }
}
