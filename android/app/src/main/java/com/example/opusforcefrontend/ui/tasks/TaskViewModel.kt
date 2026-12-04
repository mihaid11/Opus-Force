package com.example.opusforcefrontend.ui.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opusforcefrontend.data.api.RetrofitClient
import com.example.opusforcefrontend.data.api.Task
import kotlinx.coroutines.launch

class TaskViewModel : ViewModel() {

    var tasks by mutableStateOf<List<Task>>(emptyList())
    var selected by mutableStateOf<Task?>(null)
    var message by mutableStateOf("")

    fun loadTasks() {
        viewModelScope.launch {
            try {
                tasks = RetrofitClient.api.getTasks()
                message = "GET toate: OK"
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun loadTask(id: Long) {
        viewModelScope.launch {
            try {
                selected = RetrofitClient.api.getTask(id)
                message = "GET pe ID: OK"
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun createTask(title: String, description: String) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.createTask(Task(title = title, description = description))
                tasks = RetrofitClient.api.getTasks()
                message = "POST nou: OK"
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }
}