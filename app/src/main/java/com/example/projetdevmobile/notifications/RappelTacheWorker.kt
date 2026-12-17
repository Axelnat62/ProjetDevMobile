package com.example.projetdevmobile.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.projetdevmobile.MainActivity
import com.example.projetdevmobile.data.FournisseurRepository
import com.example.projetdevmobile.model.Evenement
import com.example.projetdevmobile.model.Groupe
import com.example.projetdevmobile.model.Tache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RappelTacheWorker(
    context: Context,
    parametres: WorkerParameters
) : CoroutineWorker(context, parametres) {
    private val preferences = context.getSharedPreferences("rappels_envoyes", Context.MODE_PRIVATE)

    override suspend fun doWork(): Result {
        if (!notificationsAutorisees()) return Result.success()

        return try {
            val repository = FournisseurRepository.obtenir(applicationContext)
            val maintenant = System.currentTimeMillis()
            val limite = maintenant + DELAI_RAPPEL_MILLIS

            repository.groupes.first().forEach { groupe ->
                val moi = repository.monColocataireId(groupe.id)
                val colocataires = repository.observerColocataires(groupe.id).first()
                repository.observerTaches(groupe.id).first()
                    .filter { !it.faite && it.echeanceMillis <= limite }
                    .filter { moi == null || it.assigneId == moi }
                    .forEach { tache ->
                        val cle = "${tache.id}_${tache.echeanceMillis}"
                        if (!preferences.contains(cle)) {
                            val nom = colocataires.firstOrNull { it.id == tache.assigneId }?.nom
                            afficher(groupe, tache, nom, enRetard = tache.echeanceMillis < maintenant)
                            preferences.edit().putBoolean(cle, true).apply()
                        }
                    }

                repository.observerEvenements(groupe.id).first()
                    .filter { it.dateMillis in maintenant..limite }
                    .forEach { evenement ->
                        val cle = "evt_${evenement.id}_${evenement.dateMillis}"
                        if (!preferences.contains(cle)) {
                            afficherEvenement(groupe, evenement)
                            preferences.edit().putBoolean(cle, true).apply()
                        }
                    }
            }
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun notificationsAutorisees(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    private fun afficher(groupe: Groupe, tache: Tache, nom: String?, enRetard: Boolean) {
        val heure = SimpleDateFormat("EEE d MMM 'à' HH'h'mm", Locale.CANADA_FRENCH)
            .format(Date(tache.echeanceMillis))
        val titre = if (enRetard) "Tâche en retard : ${tache.titre}" else "Rappel : ${tache.titre}"
        val texte = if (nom != null) {
            "$nom, c'est ton tour ! Échéance : $heure"
        } else {
            "Échéance : $heure"
        }

        envoyer(tache.id.hashCode(), titre, texte, groupe.nom)
    }

    private fun afficherEvenement(groupe: Groupe, evenement: Evenement) {
        val heure = SimpleDateFormat("EEE d MMM 'à' HH'h'mm", Locale.CANADA_FRENCH)
            .format(Date(evenement.dateMillis))
        envoyer(
            identifiant = ("evt" + evenement.id).hashCode(),
            titre = "Événement : ${evenement.titre}",
            texte = "Prévu le $heure",
            groupe = groupe.nom
        )
    }

    private fun envoyer(identifiant: Int, titre: String, texte: String, groupe: String) {
        val ouvrirApp = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(applicationContext, RappelsTaches.ID_CANAL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(titre)
            .setContentText(texte)
            .setSubText(groupe)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(ouvrirApp)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(identifiant, notification)
        } catch (e: SecurityException) {
            return
        }
    }

    companion object {
        private const val DELAI_RAPPEL_MILLIS = 24L * 60 * 60 * 1000
    }
}
