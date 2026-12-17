package com.example.projetdevmobile.model

data class Depense(
    val id: Long = 0,
    val titre: String,
    val montant: Double,
    val payeurId: Long,
    val dateMillis: Long
)
