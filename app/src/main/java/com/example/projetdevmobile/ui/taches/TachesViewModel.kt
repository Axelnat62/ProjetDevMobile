package com.example.projetdevmobile.ui.taches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.Colocataire
import com.example.projetdevmobile.model.Tache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/** Une tâche prête à afficher : on ajoute le nom de la personne et l'état "en retard". */
data class TacheLigne(
    val tache: Tache,
    val nomAssigne: String,
    val enRetard: Boolean
)

data class TachesUiState(
    val colocataires: List<Colocataire> = emptyList(),
    val taches: List<TacheLigne> = emptyList(),
    val nombreAFaire: Int = 0,
    val nombreEnRetard: Int = 0,
    val chargement: Boolean = true,
    val erreur: String? = null
)

class TachesViewModel(
    private val repository: ColocRepository,
    private val groupeId: Long
) : ViewModel() {

    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TachesUiState> = combine(
        repository.observerColocataires(groupeId),
        repository.observerTaches(groupeId),
        _erreur
    ) { colocataires, taches, erreur ->
        val maintenant = System.currentTimeMillis()
        val lignes = taches.map { tache ->
            TacheLigne(
                tache = tache,
                nomAssigne = colocataires.firstOrNull { it.id == tache.assigneId }?.nom ?: "Personne",
                enRetard = !tache.faite && tache.echeanceMillis < maintenant
            )
        }
        TachesUiState(
            colocataires = colocataires,
            taches = lignes,
            nombreAFaire = lignes.count { !it.tache.faite },
            nombreEnRetard = lignes.count { it.enRetard },
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TachesUiState()
    )

    /**
     * @param joursAvantEcheance 0 = aujourd'hui, 1 = demain, 7 = dans une semaine
     */
    fun ajouterTache(titre: String, assigneId: Long?, joursAvantEcheance: Int, recurrente: Boolean) {
        if (titre.isBlank()) {
            _erreur.value = "Donne un nom à la tâche."
            return
        }
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.ajouterTache(
                    groupeId = groupeId,
                    titre = titre,
                    assigneId = assigneId,
                    echeanceMillis = calculerEcheance(joursAvantEcheance),
                    recurrente = recurrente
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'ajouter la tâche."
            }
        }
    }

    fun basculerTache(id: Long) {
        viewModelScope.launch {
            try {
                repository.basculerTache(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de mettre à jour la tâche."
            }
        }
    }

    fun supprimerTache(id: Long) {
        viewModelScope.launch {
            try {
                repository.supprimerTache(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer la tâche."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }

    /** Échéance fixée à 18 h le jour choisi. */
    private fun calculerEcheance(jours: Int): Long {
        val calendrier = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, jours)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendrier.timeInMillis
    }
}
