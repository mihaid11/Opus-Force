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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Android 17+ cere permisiune runtime pentru retea locala (backend pe 10.0.2.2)
        if (Build.VERSION.SDK_INT >= 37) {
            requestPermissions(arrayOf("android.permission.ACCESS_LOCAL_NETWORK"), 0)
        }
        setContent {
            var loggedIn by remember { mutableStateOf(false) }
            OpusForceFrontendTheme {
                Scaffold { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        if(loggedIn){
                            TaskTestScreen()
                        }else{
                            LoginScreen(onSuccess = {loggedIn = true})
                        }
                    }
                }
            }
        }
    }
}