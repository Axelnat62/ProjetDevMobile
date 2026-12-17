package com.example.projetdevmobile.model

/**
 * Une tâche ménagère d'une colocation.
 * - assigneId : le colocataire responsable (null si personne)
 * - echeanceMillis : date limite (en millisecondes)
 * - recurrente : si vrai, la tâche revient chaque semaine et passe au colocataire suivant
 */
data class Tache(
    val id: Long = 0,
    val titre: String,
    val assigneId: Long?,
    val echeanceMillis: Long,
    val recurrente: Boolean = false,
    val faite: Boolean = false
)
