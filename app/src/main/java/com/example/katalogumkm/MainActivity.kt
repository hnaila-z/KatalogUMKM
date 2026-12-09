package com.example.katalogumkm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.katalogumkm.navigation.NavGraph
import com.example.katalogumkm.ui.theme.KatalogUMKMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KatalogUMKMTheme {
                NavGraph()
            }
        }
    }
}