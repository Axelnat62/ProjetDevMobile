package com.example.projetdevmobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.data.FirestoreColocRepository
import com.example.projetdevmobile.data.RoomColocRepository
import com.example.projetdevmobile.data.local.ColocDatabase
import com.example.projetdevmobile.navigation.ColocNavigation
import com.example.projetdevmobile.ui.theme.ProjetDevMobileTheme

private const val UTILISER_FIREBASE = true

class MainActivity : ComponentActivity() {

    private val repository: ColocRepository by lazy {
        if (UTILISER_FIREBASE) {
            FirestoreColocRepository()
        } else {
            RoomColocRepository(ColocDatabase.getInstance(applicationContext))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjetDevMobileTheme {
                ColocNavigation(repository = repository)
            }
        }
    }
}
