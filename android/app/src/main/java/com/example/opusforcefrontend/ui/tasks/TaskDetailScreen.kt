package com.example.opusforcefrontend.ui.tasks

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TaskDetailScreen(taskId: Long, onBack: () -> Unit, vm: TaskViewModel = viewModel()) {
    LaunchedEffect(taskId) {
        vm.chain = emptyList()
        vm.selected = null
        vm.loadTask(taskId)
        vm.loadChain(taskId)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = onBack) { Text("Inapoi") }

        Text("Lantul de alocare", style = MaterialTheme.typography.titleMedium)
        ChainView(vm.chain)

        Card(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(vm.selected?.title ?: "", style = MaterialTheme.typography.titleLarge)
                Text(vm.selected?.description ?: "")
                Text("Status: ${vm.selected?.status ?: ""}")
            }
        }

        Text(vm.message)
    }
}
