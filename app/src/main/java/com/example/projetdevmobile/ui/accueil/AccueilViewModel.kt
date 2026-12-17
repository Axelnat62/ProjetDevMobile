package com.example.projetdevmobile.ui.accueil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.Groupe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccueilUiState(
    val groupes: List<Groupe> = emptyList(),
    val chargement: Boolean = true,
    val erreur: String? = null
)

class AccueilViewModel(
    private val repository: ColocRepository
) : ViewModel() {
    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AccueilUiState> = combine(
        repository.groupes,
        _erreur
    ) { groupes, erreur ->
        AccueilUiState(
            groupes = groupes,
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AccueilUiState()
    )

    fun creerGroupe(nom: String, monPrenom: String) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.creerGroupe(nom, monPrenom)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de créer le groupe."
            }
        }
    }

    fun rejoindreGroupe(code: String, monPrenom: String) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.rejoindreGroupe(code, monPrenom)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de rejoindre le groupe."
            }
        }
    }

    fun supprimerGroupe(groupeId: Long) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.supprimerGroupe(groupeId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer le groupe."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }
}
