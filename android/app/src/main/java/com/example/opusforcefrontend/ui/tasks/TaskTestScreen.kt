package com.example.opusforcefrontend.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.example.opusforcefrontend.data.api.TaskStatus

@Composable
fun TaskTestScreen(
    onGoToGroups: () -> Unit,
    onSendTask: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
    onLogout: () -> Unit,
    vm: TaskViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Button(onClick = onGoToGroups) {
            Text("Grupuri")
        }

        Button(onClick = {
            vm.tasks = emptyList()
            vm.message = ""
            onLogout()
        }) {
            Text("Log out")
        }

        Text("Task nou")
        TextField(value = title, onValueChange = { title = it }, label = { Text("Titlu") })
        TextField(value = description, onValueChange = { description = it }, label = { Text("Descriere") })

        Button(onClick = { vm.createTask(title, description) }) {
            Text("Creeaza task")
        }

        Text(vm.message)

        Button(onClick = { vm.loadTasks() }) {
            Text("Incarca task-urile")
        }

        for (t in vm.tasks) {
            Text("#${t.id} ${t.title} - ${t.status}")
            Row {
                if (t.status != TaskStatus.done) {
                    Button(onClick = { vm.nextStatus(t) }) {
                        if (t.status == TaskStatus.in_progress) {
                            Text("Termina")
                        } else {
                            Text("Incepe")
                        }
                    }
                }
                Button(onClick = {
                    if (t.id != null) onSendTask(t.id)
                }) {
                    Text("Trimite task")
                }
                Button(onClick = {
                    if (t.id != null) onOpenTask(t.id)
                }) {
                    Text("Detalii")
                }
            }
        }
    }
}