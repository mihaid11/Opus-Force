package com.example.opusforcefrontend

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.opusforcefrontend.ui.login.LoginScreen
import com.example.opusforcefrontend.ui.tasks.TaskTestScreen
import com.example.opusforcefrontend.ui.theme.OpusForceFrontendTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.opusforcefrontend.ui.groups.GroupScreen
import com.example.opusforcefrontend.ui.tasks.DelegateScreen
import com.example.opusforcefrontend.ui.tasks.TaskDetailScreen
import com.example.opusforcefrontend.data.api.TokenStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        TokenStore.init(this)
        enableEdgeToEdge()
        // Android 17+ cere permisiune runtime pentru retea locala (backend pe 10.0.2.2)
        if (Build.VERSION.SDK_INT >= 37) {
            requestPermissions(arrayOf("android.permission.ACCESS_LOCAL_NETWORK"), 0)
        }
        setContent {
            var screen by remember { mutableStateOf(if (TokenStore.access_token != null) "tasks" else "login") }
            var selectedTaskId by remember { mutableStateOf(0L) }

            OpusForceFrontendTheme {
                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if (screen == "login") {
                            LoginScreen(onSuccess = { screen = "tasks" })
                        } else if (screen == "tasks") {
                            TaskTestScreen(
                                onGoToGroups = { screen = "groups" },
                                onSendTask = { id ->
                                    selectedTaskId = id
                                    screen = "delegate"
                                },
                                onOpenTask = { id ->
                                    selectedTaskId = id
                                    screen = "detail"
                                },
                                onLogout = {
                                    TokenStore.access_token = null
                                    screen = "login"
                                }
                            )
                        } else if (screen == "delegate") {
                            DelegateScreen(taskId = selectedTaskId, onBack = { screen = "tasks" })
                        } else if (screen == "detail") {
                            TaskDetailScreen(taskId = selectedTaskId, onBack = { screen = "tasks" })
                        } else {
                            GroupScreen(onBack = { screen = "tasks" })
                        }
                    }
                }
            }
        }
    }
}