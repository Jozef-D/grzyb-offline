package com.example.grzyb_offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.grzyb_offline.ui.GrzybyApp
import com.example.grzyb_offline.ui.theme.GrzybyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GrzybyTheme { GrzybyApp() } }
    }
}