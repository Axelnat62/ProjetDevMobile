package com.example.projetdevmobile.ui.groupe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.Colocataire
import com.example.projetdevmobile.model.Groupe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GroupeUiState(
    val groupe: Groupe? = null,
    val colocataires: List<Colocataire> = emptyList(),
    val chargement: Boolean = true,
    val erreur: String? = null
)

class GroupeViewModel(
    private val repository: ColocRepository
) : ViewModel() {

    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<GroupeUiState> = combine(
        repository.groupe,
        repository.colocataires,
        _erreur
    ) { groupe, colocataires, erreur ->
        GroupeUiState(
            groupe = groupe,
            colocataires = colocataires,
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GroupeUiState()
    )

    fun enregistrerGroupe(nom: String, codeInvitation: String) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.enregistrerGroupe(nom, codeInvitation)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'enregistrer le groupe."
            }
        }
    }

    fun ajouterColocataire(nom: String) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.ajouterColocataire(nom)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'ajouter le colocataire."
            }
        }
    }

    fun supprimerColocataire(id: Long) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.supprimerColocataire(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer le colocataire."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }
}