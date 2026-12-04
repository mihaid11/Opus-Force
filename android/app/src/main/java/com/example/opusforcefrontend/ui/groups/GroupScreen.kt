package com.example.opusforcefrontend.ui.groups

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.opusforcefrontend.data.api.Group

@Composable
fun GroupScreen(onBack: () -> Unit, vm: GroupViewModel = viewModel()) {
    var name by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.loadGroups()
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Button(onClick = onBack) {
            Text("Inapoi la task-uri")
        }

        TextField(value = name, onValueChange = { name = it }, label = { Text("Nume grup") })

        Button(onClick = {
            vm.createGroup(name)
            name = ""
        }) {
            Text("Creeaza grup")
        }

        Button(onClick = { vm.loadGroups() }) {
            Text("Incarca grupurile")
        }

        Text(vm.message)

        for (g in vm.groups) {
            GroupItem(group = g, onAdd = { email -> vm.addMember(g, email) })
        }
    }
}

@Composable
fun GroupItem(group: Group, onAdd: (String) -> Unit) {
    var email by remember(group.id) { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("#${group.id} ${group.name}", style = MaterialTheme.typography.titleMedium)
            Text(
                "Membri: " + group.users.joinToString { it.email },
                style = MaterialTheme.typography.bodySmall
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email membru") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAdd(email)
                        email = ""
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Add")
                }
            }
        }
    }
}
