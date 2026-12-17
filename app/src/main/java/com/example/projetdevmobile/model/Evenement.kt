package com.example.projetdevmobile.model

data class Evenement(
    val id: Long = 0,
    val titre: String,
    val dateMillis: Long,
    val description: String = ""
)
