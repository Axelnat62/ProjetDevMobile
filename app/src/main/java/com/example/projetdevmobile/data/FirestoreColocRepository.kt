package com.example.projetdevmobile.data

import android.util.Log
import com.example.projetdevmobile.model.ArticleCourse
import com.example.projetdevmobile.model.Colocataire
import com.example.projetdevmobile.model.Depense
import com.example.projetdevmobile.model.Groupe
import com.example.projetdevmobile.model.Tache
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

/**
 * Implémentation Cloud Firestore du même contrat ColocRepository.
 * Les écrans et les ViewModels ne changent pas : seule MainActivity choisit l'implémentation.
 *
 * Modèle de données (aplani, comme recommandé dans le cours) :
 *   groupes/{id}       -> id, nom, codeInvitation, membres (liste des uid Firebase)
 *   colocataires/{id}  -> id, groupeId, nom
 *   articles/{id}      -> id, groupeId, nom, achete
 *   depenses/{id}      -> id, groupeId, titre, montant, payeurId, dateMillis
 *   taches/{id}        -> id, groupeId, titre, assigneId, echeanceMillis, recurrente, faite
 *
 * Firestore synchronise en temps réel : un ajout sur un téléphone apparaît
 * sur les téléphones des autres colocataires grâce aux SnapshotListener.
 */
class FirestoreColocRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ColocRepository {

    private val groupesRef = db.collection("groupes")
    private val colocatairesRef = db.collection("colocataires")
    private val articlesRef = db.collection("articles")
    private val depensesRef = db.collection("depenses")
    private val tachesRef = db.collection("taches")

    private val mutexConnexion = Mutex()

    // ---------------------------------------------------------------
    // Authentification anonyme : chaque appareil reçoit un uid unique
    // ---------------------------------------------------------------

    private suspend fun uidCourant(): String = mutexConnexion.withLock {
        auth.currentUser?.uid
            ?: requireNotNull(auth.signInAnonymously().await().user).uid
    }

    // ---------------------------------------------------------------
    // LECTURE (temps réel)
    // ---------------------------------------------------------------

    override val groupes: Flow<List<Groupe>> = flow {
        val uid = uidCourant()
        emitAll(
            groupesRef.whereArrayContains("membres", uid)
                .observer { it.versGroupe() }
        )
    }

    override fun observerGroupe(groupeId: Long): Flow<Groupe?> = flow {
        uidCourant()
        emitAll(
            callbackFlow<Groupe?> {
                val ecoute = groupesRef.document(groupeId.toString())
                    .addSnapshotListener { snapshot, erreur ->
                        if (erreur != null) {
                            Log.w(TAG, "Lecture du groupe impossible", erreur)
                            return@addSnapshotListener
                        }
                        trySend(snapshot?.versGroupe())
                    }
                awaitClose { ecoute.remove() }
            }
        )
    }

    override fun observerColocataires(groupeId: Long): Flow<List<Colocataire>> =
        observerDuGroupe(colocatairesRef.whereEqualTo("groupeId", groupeId)) { liste ->
            liste.mapNotNull { it.versColocataire() }.sortedBy { it.nom.lowercase() }
        }

    override fun observerArticlesCourse(groupeId: Long): Flow<List<ArticleCourse>> =
        observerDuGroupe(articlesRef.whereEqualTo("groupeId", groupeId)) { liste ->
            liste.mapNotNull { it.versArticle() }
                .sortedWith(compareBy<ArticleCourse> { it.achete }.thenByDescending { it.id })
        }

    override fun observerDepenses(groupeId: Long): Flow<List<Depense>> =
        observerDuGroupe(depensesRef.whereEqualTo("groupeId", groupeId)) { liste ->
            liste.mapNotNull { it.versDepense() }.sortedByDescending { it.dateMillis }
        }

    override fun observerTaches(groupeId: Long): Flow<List<Tache>> =
        observerDuGroupe(tachesRef.whereEqualTo("groupeId", groupeId)) { liste ->
            liste.mapNotNull { it.versTache() }
                .sortedWith(compareBy<Tache> { it.faite }.thenBy { it.echeanceMillis })
        }

    // ---------------------------------------------------------------
    // GROUPES
    // ---------------------------------------------------------------

    override suspend fun creerGroupe(nom: String, monPrenom: String): Long {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom du groupe ne peut pas être vide." }
        val uid = uidCourant()
        val id = nouvelId()
        groupesRef.document(id.toString()).set(
            mapOf(
                "id" to id,
                "nom" to nomPropre,
                "codeInvitation" to genererCodeInvitation(),
                "membres" to listOf(uid)
            )
        ).await()
        if (monPrenom.isNotBlank()) ajouterColocataire(id, monPrenom)
        return id
    }

    override suspend fun rejoindreGroupe(code: String, monPrenom: String): Long {
        val codePropre = code.trim().uppercase()
        require(codePropre.isNotBlank()) { "Entre un code d'invitation." }
        val uid = uidCourant()
        val resultat = groupesRef.whereEqualTo("codeInvitation", codePropre).limit(1).get().await()
        val document = resultat.documents.firstOrNull()
            ?: error("Aucun groupe ne correspond au code $codePropre.")
        val groupe = requireNotNull(document.versGroupe()) { "Groupe invalide." }

        document.reference.update("membres", FieldValue.arrayUnion(uid)).await()
        if (monPrenom.isNotBlank()) ajouterColocataire(groupe.id, monPrenom)
        return groupe.id
    }

    // Sur Firebase, on ne détruit pas le groupe des autres : on le quitte simplement.
    override suspend fun supprimerGroupe(groupeId: Long) {
        val uid = uidCourant()
        groupesRef.document(groupeId.toString())
            .update("membres", FieldValue.arrayRemove(uid))
            .await()
    }

    // ---------------------------------------------------------------
    // COLOCATAIRES
    // ---------------------------------------------------------------

    override suspend fun ajouterColocataire(groupeId: Long, nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom du colocataire ne peut pas être vide." }
        val id = nouvelId()
        colocatairesRef.document(id.toString()).set(
            mapOf("id" to id, "groupeId" to groupeId, "nom" to nomPropre)
        ).await()
    }

    /** Même comportement que les clés étrangères de Room, mais fait à la main. */
    override suspend fun supprimerColocataire(id: Long) {
        val lot = db.batch()
        // Ses dépenses sont supprimées (comme ON DELETE CASCADE)
        depensesRef.whereEqualTo("payeurId", id).get().await().documents.forEach {
            lot.delete(it.reference)
        }
        // Ses tâches ne sont plus assignées (comme ON DELETE SET NULL)
        tachesRef.whereEqualTo("assigneId", id).get().await().documents.forEach {
            lot.update(it.reference, "assigneId", null)
        }
        lot.delete(colocatairesRef.document(id.toString()))
        lot.commit().await()
    }

    // ---------------------------------------------------------------
    // COURSES
    // ---------------------------------------------------------------

    override suspend fun ajouterArticle(groupeId: Long, nom: String) {
        val nomPropre = nom.trim()
        require(nomPropre.isNotBlank()) { "Le nom de l'article ne peut pas être vide." }
        val id = nouvelId()
        articlesRef.document(id.toString()).set(
            mapOf("id" to id, "groupeId" to groupeId, "nom" to nomPropre, "achete" to false)
        ).await()
    }

    override suspend fun changerStatutArticle(id: Long, achete: Boolean) {
        articlesRef.document(id.toString()).update("achete", achete).await()
    }

    override suspend fun supprimerArticle(id: Long) {
        articlesRef.document(id.toString()).delete().await()
    }

    override suspend fun supprimerArticlesAchetes(groupeId: Long) {
        val achetes = articlesRef
            .whereEqualTo("groupeId", groupeId)
            .whereEqualTo("achete", true)
            .get().await()
        val lot = db.batch()
        achetes.documents.forEach { lot.delete(it.reference) }
        lot.commit().await()
    }

    // ---------------------------------------------------------------
    // DÉPENSES
    // ---------------------------------------------------------------

    override suspend fun ajouterDepense(groupeId: Long, titre: String, montant: Double, payeurId: Long) {
        val titrePropre = titre.trim()
        require(titrePropre.isNotBlank()) { "Le titre de la dépense est obligatoire." }
        require(montant > 0.0) { "Le montant doit être supérieur à 0." }
        check(colocatairesRef.document(payeurId.toString()).get().await().exists()) {
            "Le colocataire sélectionné n'existe pas."
        }
        val id = nouvelId()
        depensesRef.document(id.toString()).set(
            mapOf(
                "id" to id,
                "groupeId" to groupeId,
                "titre" to titrePropre,
                "montant" to montant,
                "payeurId" to payeurId,
                "dateMillis" to System.currentTimeMillis()
            )
        ).await()
    }

    override suspend fun supprimerDepense(id: Long) {
        depensesRef.document(id.toString()).delete().await()
    }

    // ---------------------------------------------------------------
    // TÂCHES MÉNAGÈRES
    // ---------------------------------------------------------------

    override suspend fun ajouterTache(
        groupeId: Long,
        titre: String,
        assigneId: Long?,
        echeanceMillis: Long,
        recurrente: Boolean
    ) {
        val titrePropre = titre.trim()
        require(titrePropre.isNotBlank()) { "Le nom de la tâche est obligatoire." }
        if (assigneId != null) {
            check(assigneId in idsColocataires(groupeId)) {
                "Le colocataire choisi ne fait pas partie du groupe."
            }
        }
        val id = nouvelId()
        tachesRef.document(id.toString()).set(
            mapOf(
                "id" to id,
                "groupeId" to groupeId,
                "titre" to titrePropre,
                "assigneId" to assigneId,
                "echeanceMillis" to echeanceMillis,
                "recurrente" to recurrente,
                "faite" to false
            )
        ).await()
    }

    /** Même règle de rotation que dans RoomColocRepository. */
    override suspend fun basculerTache(id: Long) {
        val document = tachesRef.document(id.toString())
        val snapshot = document.get().await()
        val tache = snapshot.versTache() ?: return
        val groupeId = snapshot.getLong("groupeId") ?: return
        val modifications: Map<String, Any?> = when {
            tache.faite -> mapOf("faite" to false)
            !tache.recurrente -> mapOf("faite" to true)
            else -> mapOf(
                "assigneId" to colocataireSuivant(groupeId, tache.assigneId),
                "echeanceMillis" to tache.echeanceMillis + UNE_SEMAINE_MILLIS
            )
        }
        document.update(modifications).await()
    }

    override suspend fun supprimerTache(id: Long) {
        tachesRef.document(id.toString()).delete().await()
    }

    private suspend fun idsColocataires(groupeId: Long): List<Long> =
        colocatairesRef.whereEqualTo("groupeId", groupeId).get().await()
            .documents.mapNotNull { it.getLong("id") }.sorted()

    private suspend fun colocataireSuivant(groupeId: Long, actuelId: Long?): Long? {
        val ids = idsColocataires(groupeId)
        if (ids.isEmpty()) return null
        val position = ids.indexOf(actuelId)
        return ids[(position + 1) % ids.size]
    }

    // ---------------------------------------------------------------
    // Outils
    // ---------------------------------------------------------------

    /** Écoute en temps réel une requête, une fois l'appareil authentifié. */
    private fun <T> observerDuGroupe(
        requete: Query,
        transformer: (List<DocumentSnapshot>) -> List<T>
    ): Flow<List<T>> = flow {
        uidCourant()
        emitAll(requete.observerDocuments(transformer))
    }

    private fun <T> Query.observer(convertir: (DocumentSnapshot) -> T?): Flow<List<T>> =
        observerDocuments { liste -> liste.mapNotNull(convertir) }

    private fun <T> Query.observerDocuments(
        transformer: (List<DocumentSnapshot>) -> List<T>
    ): Flow<List<T>> = callbackFlow {
        val ecoute = addSnapshotListener { snapshot, erreur ->
            if (erreur != null) {
                // On n'arrête pas l'app : on journalise et on garde le dernier affichage
                Log.w(TAG, "Lecture Firestore impossible", erreur)
                return@addSnapshotListener
            }
            trySend(transformer(snapshot?.documents.orEmpty()))
        }
        awaitClose { ecoute.remove() }
    }

    // Les écrans utilisent des identifiants Long : on en génère un aléatoire,
    // qui sert aussi de nom de document dans Firestore.
    private fun nouvelId(): Long = Random.nextLong(1, Long.MAX_VALUE)

    private fun genererCodeInvitation(): String {
        val caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { caracteres.random() }.joinToString("")
    }

    // Conversion document Firestore -> modèle de l'application
    private fun DocumentSnapshot.versGroupe(): Groupe? {
        val id = getLong("id") ?: return null
        return Groupe(
            id = id,
            nom = getString("nom").orEmpty(),
            codeInvitation = getString("codeInvitation").orEmpty()
        )
    }

    private fun DocumentSnapshot.versColocataire(): Colocataire? {
        val id = getLong("id") ?: return null
        return Colocataire(id = id, nom = getString("nom").orEmpty())
    }

    private fun DocumentSnapshot.versArticle(): ArticleCourse? {
        val id = getLong("id") ?: return null
        return ArticleCourse(
            id = id,
            nom = getString("nom").orEmpty(),
            achete = getBoolean("achete") ?: false
        )
    }

    private fun DocumentSnapshot.versDepense(): Depense? {
        val id = getLong("id") ?: return null
        return Depense(
            id = id,
            titre = getString("titre").orEmpty(),
            montant = getDouble("montant") ?: 0.0,
            payeurId = getLong("payeurId") ?: return null,
            dateMillis = getLong("dateMillis") ?: 0L
        )
    }

    private fun DocumentSnapshot.versTache(): Tache? {
        val id = getLong("id") ?: return null
        return Tache(
            id = id,
            titre = getString("titre").orEmpty(),
            assigneId = getLong("assigneId"),
            echeanceMillis = getLong("echeanceMillis") ?: 0L,
            recurrente = getBoolean("recurrente") ?: false,
            faite = getBoolean("faite") ?: false
        )
    }

    companion object {
        private const val TAG = "FirestoreColocRepo"
        private const val UNE_SEMAINE_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}
