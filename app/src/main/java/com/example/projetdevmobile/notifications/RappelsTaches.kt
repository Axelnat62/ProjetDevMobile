package com.example.projetdevmobile.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object RappelsTaches {
    const val ID_CANAL = "rappels_taches"
    private const val TRAVAIL_PERIODIQUE = "rappels_taches_periodique"
    private const val TRAVAIL_IMMEDIAT = "rappels_taches_immediat"

    fun initialiser(context: Context) {
        creerCanal(context)
        val requete = PeriodicWorkRequestBuilder<RappelTacheWorker>(1, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            TRAVAIL_PERIODIQUE,
            ExistingPeriodicWorkPolicy.KEEP,
            requete
        )
    }

    fun verifierMaintenant(context: Context) {
        val requete = OneTimeWorkRequestBuilder<RappelTacheWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            TRAVAIL_IMMEDIAT,
            ExistingWorkPolicy.REPLACE,
            requete
        )
    }

    private fun creerCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                ID_CANAL,
                "Rappels des tâches",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Rappels des tâches ménagères à faire bientôt ou en retard"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }
}
