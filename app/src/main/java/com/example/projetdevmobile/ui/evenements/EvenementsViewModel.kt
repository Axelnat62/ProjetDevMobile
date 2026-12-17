package com.example.projetdevmobile.ui.evenements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.Evenement
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class JourEvenements(
    val libelle: String,
    val evenements: List<Evenement>
)

data class EvenementsUiState(
    val aVenir: List<JourEvenements> = emptyList(),
    val passes: List<Evenement> = emptyList(),
    val chargement: Boolean = true,
    val erreur: String? = null
)

class EvenementsViewModel(
    private val repository: ColocRepository,
    private val groupeId: Long
) : ViewModel() {

    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<EvenementsUiState> = combine(
        repository.observerEvenements(groupeId),
        _erreur
    ) { evenements, erreur ->
        val maintenant = System.currentTimeMillis()
        val (aVenir, passes) = evenements.partition { it.dateMillis >= maintenant }
        EvenementsUiState(
            aVenir = aVenir
                .groupBy { debutDuJour(it.dateMillis) }
                .toSortedMap()
                .map { (jour, liste) -> JourEvenements(libelleJour(jour), liste.sortedBy { it.dateMillis }) },
            passes = passes.sortedByDescending { it.dateMillis },
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EvenementsUiState()
    )

    fun ajouterEvenement(
        titre: String,
        description: String,
        dateChoisieUtcMillis: Long,
        heure: Int,
        minute: Int
    ) {
        if (titre.isBlank()) {
            _erreur.value = "Donne un nom à l'événement."
            return
        }
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.ajouterEvenement(
                    groupeId = groupeId,
                    titre = titre,
                    dateMillis = combinerDateEtHeure(dateChoisieUtcMillis, heure, minute),
                    description = description
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'ajouter l'événement."
            }
        }
    }

    fun supprimerEvenement(id: Long) {
        viewModelScope.launch {
            try {
                repository.supprimerEvenement(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer l'événement."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }

    private fun combinerDateEtHeure(dateUtcMillis: Long, heure: Int, minute: Int): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = dateUtcMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(
                utc.get(Calendar.YEAR),
                utc.get(Calendar.MONTH),
                utc.get(Calendar.DAY_OF_MONTH),
                heure,
                minute
            )
        }.timeInMillis
    }

    private fun debutDuJour(millis: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun libelleJour(debutJour: Long): String {
        val aujourdhui = debutDuJour(System.currentTimeMillis())
        val demain = Calendar.getInstance().apply {
            timeInMillis = aujourdhui
            add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        return when (debutJour) {
            aujourdhui -> "Aujourd'hui"
            demain -> "Demain"
            else -> SimpleDateFormat("EEEE d MMMM", Locale.CANADA_FRENCH)
                .format(Date(debutJour))
                .replaceFirstChar { it.uppercase() }
        }
    }
}
