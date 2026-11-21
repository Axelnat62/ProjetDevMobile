package com.example.projetdevmobile.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetdevmobile.data.ColocRepository
import com.example.projetdevmobile.model.ArticleCourse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CoursesUiState(
    val articles: List<ArticleCourse> = emptyList(),
    val nombreRestants: Int = 0,
    val nombreAchetes: Int = 0,
    val chargement: Boolean = true,
    val erreur: String? = null
)

class CoursesViewModel(
    private val repository: ColocRepository,
    private val groupeId: Long
) : ViewModel() {

    private val _erreur = MutableStateFlow<String?>(null)

    val uiState: StateFlow<CoursesUiState> = combine(
        repository.observerArticlesCourse(groupeId),
        _erreur
    ) { articles, erreur ->
        CoursesUiState(
            articles = articles,
            nombreRestants = articles.count { !it.achete },
            nombreAchetes = articles.count { it.achete },
            chargement = false,
            erreur = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CoursesUiState()
    )

    fun ajouterArticle(nom: String) {
        viewModelScope.launch {
            try {
                _erreur.value = null
                repository.ajouterArticle(groupeId, nom)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible d'ajouter l'article."
            }
        }
    }

    fun basculerAchete(article: ArticleCourse) {
        viewModelScope.launch {
            try {
                repository.changerStatutArticle(article.id, !article.achete)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de mettre à jour l'article."
            }
        }
    }

    fun supprimerArticle(id: Long) {
        viewModelScope.launch {
            try {
                repository.supprimerArticle(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de supprimer l'article."
            }
        }
    }

    fun nettoyerAchetes() {
        viewModelScope.launch {
            try {
                repository.supprimerArticlesAchetes(groupeId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _erreur.value = e.message ?: "Impossible de nettoyer la liste."
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }
}