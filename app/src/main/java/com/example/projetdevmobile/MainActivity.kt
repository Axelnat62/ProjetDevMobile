package com.example.projetdevmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.example.projetdevmobile.data.RoomColocRepository
import com.example.projetdevmobile.data.local.ColocDatabase
import com.example.projetdevmobile.navigation.ColocNavigation

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        RoomColocRepository(ColocDatabase.getInstance(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                ColocNavigation(repository = repository)
            }
        }
    }
}