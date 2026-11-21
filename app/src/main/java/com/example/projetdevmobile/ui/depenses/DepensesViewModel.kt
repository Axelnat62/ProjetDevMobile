package com.example.projetdevmobile.ui.depenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.Colocataire
import com.example.projetdevmobile.model.Depense
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DepenseLigne(
    val depense: Depense,
    val nomPayeur: String
)

data class SoldeColocataire(
    val colocataire: Colocataire,
    val totalPaye: Double,
    val solde: Double
)

data class Remboursement(
    val debiteur: String,
    val creancier: String,
    val montant: Double
)

data class DepensesUiState(
    val colocataires: List<Colocataire> = emptyList(),
    val depenses: List<DepenseLigne> = emptyList(),
    val totalDepenses: Double = 0.0,
    val partParPersonne: Double = 0.0,
    val soldes: List<SoldeColocataire> = emptyList(),
    val remboursements: List<Remboursement> = emptyList(),
    val chargement: Boolean = true,
    val erreur: String? = null
)

class DepensesViewModel(
    private val repository: ColocRepository,
    private val groupeId: Long
) : ViewModel() {

    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DepensesUiState> = combine(
        repository.observerColocataires(groupeId),
        repository.observerDepenses(groupeId),
        _erreur
    ) { colocataires, depenses, erreur ->
        val total = depenses.sumOf { it.montant }
        val part = if (colocataires.isNotEmpty()) total / colocataires.size else 0.0

        val lignes = depenses.map { depense ->
            val nomPayeur = colocataires.firstOrNull { it.id == depense.payeurId }?.nom ?: "Inconnu"
            DepenseLigne(depense = depense, nomPayeur = nomPayeur)
        }

        val soldes = colocataires.map { coloc ->
            val paye = depenses.filter { it.payeurId == coloc.id }.sumOf { it.montant }
            SoldeColocataire(
                colocataire = coloc,
                totalPaye = paye,
                solde = paye - part
            )
        }

        DepensesUiState(
            colocataires = colocataires,
            depenses = lignes,
            totalDepenses = total,
            partParPersonne = part,
            soldes = soldes,
            remboursements = calculerRemboursements(soldes),
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DepensesUiState()
    )

    fun ajouterDepense(titre: String, montantTexte: String, payeurId: Long?) {
        val montant = montantTexte.trim().replace(',', '.').toDoubleOrNull()
        if (montant == null || montant <= 0.0) {
            _erreur.value = "Entre un montant valide supérieur à 0."
            return
        }
        if (payeurId == null) {
            _erreur.value = "Sélectionne qui a payé la dépense."
            return
        }

        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.ajouterDepense(groupeId, titre, montant, payeurId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'ajouter la dépense."
            }
        }
    }

    fun supprimerDepense(id: Long) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.supprimerDepense(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer la dépense."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }

    private fun calculerRemboursements(soldes: List<SoldeColocataire>): List<Remboursement> {
        val debiteurs = soldes
            .filter { it.solde < -0.01 }
            .map { it.colocataire.nom to -it.solde }
            .toMutableList()
        val creanciers = soldes
            .filter { it.solde > 0.01 }
            .map { it.colocataire.nom to it.solde }
            .toMutableList()

        val resultat = mutableListOf<Remboursement>()
        var i = 0
        var j = 0
        while (i < debiteurs.size && j < creanciers.size) {
            val (nomDebiteur, dette) = debiteurs[i]
            val (nomCreancier, creance) = creanciers[j]
            val montant = minOf(dette, creance)

            if (montant > 0.01) {
                resultat.add(Remboursement(nomDebiteur, nomCreancier, montant))
            }

            val resteDette = dette - montant
            val resteCreance = creance - montant

            if (resteDette <= 0.01) i++ else debiteurs[i] = nomDebiteur to resteDette
            if (resteCreance <= 0.01) j++ else creanciers[j] = nomCreancier to resteCreance
        }
        return resultat
    }
}