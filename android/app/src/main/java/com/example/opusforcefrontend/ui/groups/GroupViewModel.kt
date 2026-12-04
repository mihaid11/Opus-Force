package com.example.opusforcefrontend.ui.groups

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opusforcefrontend.data.api.AddMember
import com.example.opusforcefrontend.data.api.Group
import com.example.opusforcefrontend.data.api.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.HttpException

class GroupViewModel : ViewModel() {

    var groups by mutableStateOf<List<Group>>(emptyList())
    var message by mutableStateOf("")

    fun loadGroups() {
        viewModelScope.launch {
            try {
                groups = RetrofitClient.api.getGroups()
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun createGroup(name: String) {
        if (name.isBlank()) {
            message = "Scrie un nume"
            return
        }
        viewModelScope.launch {
            try {
                RetrofitClient.api.createGroup(Group(name = name))
                groups = RetrofitClient.api.getGroups()
                message = "Grup creat"
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun addMember(group: Group, email: String) {
        val groupId = group.id ?: return
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            message = "Scrie un email"
            return
        }
        if (group.users.any { it.email == cleanEmail }) {
            message = "$cleanEmail e deja in grupul ${group.name}"
            return
        }
        viewModelScope.launch {
            try {
                RetrofitClient.api.addMember(groupId, AddMember(cleanEmail))
                groups = RetrofitClient.api.getGroups()
                message = "$cleanEmail adaugat in grupul ${group.name}"
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string() ?: ""
                message = when {
                    "User not found" in body -> "Nu exista niciun cont cu emailul $cleanEmail"
                    "Group not found" in body -> "Grupul nu exista sau nu esti membru"
                    else -> "Eroare: ${e.code()} $body"
                }
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }
}