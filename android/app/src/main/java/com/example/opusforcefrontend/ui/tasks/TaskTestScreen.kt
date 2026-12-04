package com.example.opusforcefrontend.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TaskTestScreen(vm: TaskViewModel = viewModel()) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var idText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextField(value = title, onValueChange = { title = it }, label = { Text("Titlu") })
        TextField(value = description, onValueChange = { description = it }, label = { Text("Descriere") })
        TextField(value = idText, onValueChange = { idText = it }, label = { Text("ID") })

        Button(onClick = { vm.loadTasks() }) {
            Text("GET toate")
        }

        Button(onClick = {
            val id = idText.toLongOrNull()
            if (id != null) vm.loadTask(id)
        }) {
            Text("GET pe ID")
        }

        Button(onClick = { vm.createTask(title, description) }) {
            Text("POST nou")
        }

        Text(vm.message)

        val task = vm.selected
        if (task != null) {
            Text("Selectat: #${task.id} ${task.title} - ${task.status}")
        }

        Text("Toate task-urile:")
        for (t in vm.tasks) {
            Text("#${t.id} ${t.title} - ${t.status}")
        }
    }
}