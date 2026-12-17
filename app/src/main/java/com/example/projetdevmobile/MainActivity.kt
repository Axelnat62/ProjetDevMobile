package com.example.projetdevmobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.data.FournisseurRepository
import com.example.projetdevmobile.navigation.ColocNavigation
import com.example.projetdevmobile.notifications.RappelsTaches
import com.example.projetdevmobile.ui.theme.ProjetDevMobileTheme

class MainActivity : ComponentActivity() {
    private val repository: ColocRepository by lazy {
        FournisseurRepository.obtenir(applicationContext)
    }

    private val demandePermissionNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RappelsTaches.initialiser(applicationContext)
        demanderPermissionNotifications()
        setContent {
            ProjetDevMobileTheme {
                ColocNavigation(repository = repository)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        RappelsTaches.verifierMaintenant(applicationContext)
    }

    private fun demanderPermissionNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            demandePermissionNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
