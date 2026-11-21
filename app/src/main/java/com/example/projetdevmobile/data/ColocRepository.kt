package com.example.projetdevmobile.data

import com.example.projetdevmobile.data.local.ArticleCourseEntity
import com.example.projetdevmobile.data.local.ColocDatabase
import com.example.projetdevmobile.data.local.ColocataireEntity
import com.example.projetdevmobile.data.local.DepenseEntity
import com.example.projetdevmobile.data.local.GroupeEntity
import com.example.projetdevmobile.model.ArticleCourse
import com.example.projetdevmobile.model.Colocataire
import com.example.projetdevmobile.model.Depense
import com.example.projetdevmobile.model.Groupe
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
interface ColocRepository {
    val groupe: Flow<Groupe?>
    val colocataires: Flow<List<Colocataire>>
    val articlesCourse: Flow<List<ArticleCourse>>
    val depenses: Flow<List<Depense>>

    suspend fun enregistrerGroupe(nom: String, codeInvitation: String)
    suspend fun ajouterColocataire(nom: String)
    suspend fun supprimerColocataire(id: Long)

    suspend fun ajouterArticle(nom: String)
    suspend fun changerStatutArticle(id: Long, achete: Boolean)
    suspend fun supprimerArticle(id: Long)
    suspend fun supprimerArticlesAchetes()

    suspend fun ajouterDepense(titre: String, montant: Double, payeurId: Long)
    suspend fun supprimerDepense(id: Long)
}

class RoomColocRepository(
    private val db: ColocDatabase
) : ColocRepository {

    private val groupeDao = db.groupeDao()
    private val courseDao = db.courseDao()
    private val depenseDao = db.depenseDao()

    override val groupe: Flow<Groupe?> =
        groupeDao.observerGroupe().map { entity ->
            entity?.let {
                Groupe(
                    id = it.id,
                    nom = it.nom,
                    codeInvitation = it.codeInvitation
                )
            }
        }

    override val colocataires: Flow<List<Colocataire>> =
        groupeDao.observerColocataires().map { liste ->
            liste.map { Colocataire(id = it.id, nom = it.nom) }
        }

    override val articlesCourse: Flow<List<ArticleCourse>> =
        courseDao.observerArticles().map { liste ->
            liste.map { ArticleCourse(id = it.id, nom = it.nom, achete = it.achete) }
        }

    override val depenses: Flow<List<Depense>> =
        depenseDao.observerDepenses().map { liste ->
            liste.map {
                Depense(
                    id = it.id,
                    titre = it.titre,
                    montant = it.montant,
                    payeurId = it.payeurId,
                    dateMillis = it.dateMillis
                )
            }
        }

    override suspend fun enregistrerGroupe(nom: String, codeInvitation: String) {
        val nomPropre = nom.trim()
        val codePropre = codeInvitation.trim().uppercase()
        require(nomPropre.isNotBlank()) { "Le nom du groupe ne peut pas être vide." }
        require(codePropre.isNotBlank()) { "Le code d'invitation ne peut pas être vide." }

        // On fixe id = 1L pour garder un seul groupe actif et pouvoir le modifier
        groupeDao.enregistrerGroupe(
            GroupeEntity(id = 1L, nom = nomPropre, codeInvitation = codePropre)
        )
    }

    override suspend fun ajouterColocataire(nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom du colocataire ne peut pas être vide." }
        groupeDao.insererColocataire(ColocataireEntity(nom = nomPropre))
    }

    override suspend fun supprimerColocataire(id: Long) {
        groupeDao.supprimerColocataire(id)
    }

    override suspend fun ajouterArticle(nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom de l'article ne peut pas être vide." }
        courseDao.inserer(ArticleCourseEntity(nom = nomPropre, achete = false))
    }

    override suspend fun changerStatutArticle(id: Long, achete: Boolean) {
        courseDao.changerStatut(id, achete)
    }

    override suspend fun supprimerArticle(id: Long) {
        courseDao.supprimer(id)
    }

    override suspend fun supprimerArticlesAchetes() {
        courseDao.supprimerAchetes()
    }

    override suspend fun ajouterDepense(titre: String, montant: Double, payeurId: Long) {
        val titrePropre = titre.trim()
        require(titrePropre.isNotBlank()) { "Le titre de la dépense est obligatoire." }
        require(montant > 0.0) { "Le montant doit être supérieur à 0." }
        check(groupeDao.colocataireExiste(payeurId)) { "Le colocataire sélectionné n'existe pas." }

        depenseDao.inserer(
            DepenseEntity(
                titre = titrePropre,
                montant = montant,
                payeurId = payeurId,
                dateMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun supprimerDepense(id: Long) {
        depenseDao.supprimer(id)
    }
}