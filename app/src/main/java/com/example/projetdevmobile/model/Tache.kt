package com.example.projetdevmobile.model

data class Tache(
    val id: Long = 0,
    val titre: String,
    val assigneId: Long?,
    val echeanceMillis: Long,
    val recurrente: Boolean = false,
    val faite: Boolean = false
)
