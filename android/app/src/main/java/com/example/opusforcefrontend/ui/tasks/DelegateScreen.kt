package com.example.opusforcefrontend.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
fun DelegateScreen(taskId: Long, onBack: () -> Unit, vm: TaskViewModel = viewModel()) {
    var email by remember { mutableStateOf("") }
    var groupIdText by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = onBack) {
            Text("Inapoi")
        }

        Text("Trimite task-ul #$taskId")

        TextField(value = email, onValueChange = { email = it }, label = { Text("Email user") })
        Button(onClick = { vm.assignToUser(taskId, email) }) {
            Text("Deleaga catre user")
        }

        TextField(value = groupIdText, onValueChange = { groupIdText = it }, label = { Text("ID grup") })
        Button(onClick = {
            val groupId = groupIdText.toLongOrNull()
            if (groupId != null) vm.assignToGroup(taskId, groupId)
        }) {
            Text("Deleaga catre grup")
        }

        Text(vm.message)
    }
}