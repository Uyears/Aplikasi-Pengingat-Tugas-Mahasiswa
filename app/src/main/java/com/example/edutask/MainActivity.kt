package com.example.edutask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.edutask.ui.EduTaskApp
import com.example.edutask.ui.theme.EduTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as EduTaskApplication).container
        setContent {
            EduTaskTheme {
                EduTaskApp(container)
            }
        }
    }
}
