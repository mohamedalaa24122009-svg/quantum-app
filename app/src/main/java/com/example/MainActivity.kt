package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.configureAppCheck
import com.example.ui.QuantumAppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check BEFORE enableEdgeToEdge / ViewModel / AI calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            QuantumAppRoot()
        }
    }
}
