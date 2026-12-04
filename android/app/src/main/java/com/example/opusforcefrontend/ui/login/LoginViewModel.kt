package com.example.opusforcefrontend.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opusforcefrontend.data.api.RetrofitClient
import com.example.opusforcefrontend.data.api.TokenStore
import com.example.opusforcefrontend.data.api.User
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    var message by mutableStateOf("")

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            message = "Completeaza emailul și parola"
            return
        }
        viewModelScope.launch {
            try {
                RetrofitClient.api.createUser(User(email = email, password = password))

                val response = RetrofitClient.api.login(User(email = email, password = password))
                TokenStore.access_token = response.access_token
                onSuccess()
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            message = "Completeaza emailul si parola"
            return
        }
        viewModelScope.launch {
            try {
                val response = RetrofitClient.api.login(User(email = email, password = password))
                TokenStore.access_token = response.access_token
                onSuccess()
            } catch (e: Exception) {
                message = "Email sau parola gresite"
            }
        }
    }
}