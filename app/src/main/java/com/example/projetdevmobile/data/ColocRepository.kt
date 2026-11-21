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
    val groupes: Flow<List<Groupe>>

    fun observerGroupe(groupeId: Long): Flow<Groupe?>
    fun observerColocataires(groupeId: Long): Flow<List<Colocataire>>
    fun observerArticlesCourse(groupeId: Long): Flow<List<ArticleCourse>>
    fun observerDepenses(groupeId: Long): Flow<List<Depense>>

    suspend fun creerGroupe(nom: String): Long
    suspend fun supprimerGroupe(groupeId: Long)

    suspend fun ajouterColocataire(groupeId: Long, nom: String)
    suspend fun supprimerColocataire(id: Long)

    suspend fun ajouterArticle(groupeId: Long, nom: String)
    suspend fun changerStatutArticle(id: Long, achete: Boolean)
    suspend fun supprimerArticle(id: Long)
    suspend fun supprimerArticlesAchetes(groupeId: Long)

    suspend fun ajouterDepense(groupeId: Long, titre: String, montant: Double, payeurId: Long)
    suspend fun supprimerDepense(id: Long)
}

class RoomColocRepository(
    private val db: ColocDatabase
) : ColocRepository {

    private val groupeDao = db.groupeDao()
    private val courseDao = db.courseDao()
    private val depenseDao = db.depenseDao()


    override val groupes: Flow<List<Groupe>> =
        groupeDao.observerGroupes().map { liste ->
            liste.map { Groupe(id = it.id, nom = it.nom, codeInvitation = it.codeInvitation) }
        }

    override fun observerGroupe(groupeId: Long): Flow<Groupe?> =
        groupeDao.observerGroupeParId(groupeId).map { entity ->
            entity?.let { Groupe(id = it.id, nom = it.nom, codeInvitation = it.codeInvitation) }
        }

    override fun observerColocataires(groupeId: Long): Flow<List<Colocataire>> =
        groupeDao.observerColocataires(groupeId).map { liste ->
            liste.map { Colocataire(id = it.id, nom = it.nom) }
        }

    override fun observerArticlesCourse(groupeId: Long): Flow<List<ArticleCourse>> =
        courseDao.observerArticles(groupeId).map { liste ->
            liste.map { ArticleCourse(id = it.id, nom = it.nom, achete = it.achete) }
        }

    override fun observerDepenses(groupeId: Long): Flow<List<Depense>> =
        depenseDao.observerDepenses(groupeId).map { liste ->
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


    override suspend fun creerGroupe(nom: String): Long {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom du groupe ne peut pas être vide." }
        val codeAuto = genererCodeInvitation()
        return groupeDao.insererGroupe(
            GroupeEntity(nom = nomPropre, codeInvitation = codeAuto)
        )
    }

    override suspend fun supprimerGroupe(groupeId: Long) {
        groupeDao.supprimerGroupe(groupeId)
    }

    override suspend fun ajouterColocataire(groupeId: Long, nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom du colocataire ne peut pas être vide." }
        groupeDao.insererColocataire(ColocataireEntity(groupeId = groupeId, nom = nomPropre))
    }

    override suspend fun supprimerColocataire(id: Long) {
        groupeDao.supprimerColocataire(id)
    }

    override suspend fun ajouterArticle(groupeId: Long, nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom de l'article ne peut pas être vide." }
        courseDao.inserer(ArticleCourseEntity(groupeId = groupeId, nom = nomPropre, achete = false))
    }

    override suspend fun changerStatutArticle(id: Long, achete: Boolean) {
        courseDao.changerStatut(id, achete)
    }

    override suspend fun supprimerArticle(id: Long) {
        courseDao.supprimer(id)
    }

    override suspend fun supprimerArticlesAchetes(groupeId: Long) {
        courseDao.supprimerAchetes(groupeId)
    }

    override suspend fun ajouterDepense(groupeId: Long, titre: String, montant: Double, payeurId: Long) {
        val titrePropre = titre.trim()
        require(titrePropre.isNotBlank()) { "Le titre de la dépense est obligatoire." }
        require(montant > 0.0) { "Le montant doit être supérieur à 0." }
        check(groupeDao.colocataireExiste(payeurId)) { "Le colocataire sélectionné n'existe pas." }

        depenseDao.inserer(
            DepenseEntity(
                groupeId = groupeId,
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

    private fun genererCodeInvitation(): String {
        val caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { caracteres.random() }.joinToString("")
    }
}