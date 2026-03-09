package com.storya.storyapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.storya.storyapp.repositorios.AuthRepository
import com.storya.storyapp.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<Resource<Boolean>?>(null)
    val loginState: StateFlow<Resource<Boolean>?> = _loginState

    private val _registroState = MutableStateFlow<Resource<Boolean>?>(null)
    val registroState: StateFlow<Resource<Boolean>?> = _registroState

    fun loginCliente(email: String, clave: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()
            val result = repository.loginCliente(email, clave)
            _loginState.value = result
        }
    }

    fun registroCliente(email: String, clave: String, nombres: String, edad: String) {
        viewModelScope.launch {
            _registroState.value = Resource.Loading()
            val result = repository.registroCliente(email, clave, nombres, edad)
            _registroState.value = result
        }
    }
    
    fun resetStates() {
         _loginState.value = null
         _registroState.value = null
    }
}
