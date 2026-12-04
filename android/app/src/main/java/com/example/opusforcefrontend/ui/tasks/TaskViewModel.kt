package com.example.opusforcefrontend.ui.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opusforcefrontend.data.api.RetrofitClient
import com.example.opusforcefrontend.data.api.StatusUpdate
import com.example.opusforcefrontend.data.api.Task
import com.example.opusforcefrontend.data.api.TaskStatus
import kotlinx.coroutines.launch
import com.example.opusforcefrontend.data.api.AssignRequest
import com.example.opusforcefrontend.data.api.ChainLink
import retrofit2.HttpException
class TaskViewModel : ViewModel() {

    var tasks by mutableStateOf<List<Task>>(emptyList())
    var selected by mutableStateOf<Task?>(null)
    var message by mutableStateOf("")
    var chain by mutableStateOf<List<ChainLink>>(emptyList())

    fun loadTasks() {
        viewModelScope.launch {
            try {
                tasks = RetrofitClient.api.getTasks()
                message = ""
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

    fun loadChain(id: Long) {
        viewModelScope.launch {
            try {
                chain = RetrofitClient.api.getChain(id)
            } catch (e: Exception) {
                message = "Eroare lant: ${e.message}"
            }
        }
    }

    fun createTask(title: String, description: String) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.createTask(Task(title = title, description = description, status = TaskStatus.todo))
                tasks = RetrofitClient.api.getTasks()
                message = ""
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun nextStatus(task: Task) {
        if (task.id == null) return

        val next = if (task.status == TaskStatus.in_progress) {
            TaskStatus.done
        } else {
            TaskStatus.in_progress
        }

        viewModelScope.launch {
            try {
                RetrofitClient.api.updateStatus(task.id, StatusUpdate(next))
                tasks = RetrofitClient.api.getTasks()
                message = ""
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun assignToUser(id: Long, email: String) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.assignTask(id, AssignRequest(email = email))
                message = "Task trimis la $email"
            } catch (e: HttpException) {
                message = assignError(e)
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    fun assignToGroup(id: Long, groupId: Long) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.assignTask(id, AssignRequest(group_id = groupId))
                message = "Task trimis la grupul $groupId"
            } catch (e: HttpException) {
                message = assignError(e)
            } catch (e: Exception) {
                message = "Eroare: ${e.message}"
            }
        }
    }

    private fun assignError(e: HttpException): String {
        val body = e.response()?.errorBody()?.string() ?: ""
        return when {
            "depth" in body -> "Limita de 3 delegari a fost atinsa"
            "already assigned" in body -> "Userul a primit deja acest task"
            e.code() == 403 -> "Nu ai dreptul sa delegi acest task"
            e.code() == 404 -> "Userul sau grupul nu exista"
            else -> "Eroare: $body"
        }
    }
}