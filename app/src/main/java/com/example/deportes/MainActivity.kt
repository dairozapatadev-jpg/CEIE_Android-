package com.example.deportes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.deportes.navigation.NavigationGraph
import com.example.deportes.ui.theme.DeportesTheme
import com.example.deportes.ui.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {

    // CREA EL VIEWMODEL AQUÍ 👇
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DeportesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    // SE PASA EL VIEWMODEL AQUÍ 👇
                    NavigationGraph(authViewModel = authViewModel)

                }
            }
        }
    }
}
