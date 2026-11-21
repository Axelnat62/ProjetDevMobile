package com.example.projetdevmobile.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "groupes")
data class GroupeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String,
    val codeInvitation: String
)

@Entity(tableName = "colocataires")
data class ColocataireEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String
)

@Entity(tableName = "articles_course")
data class ArticleCourseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String,
    val achete: Boolean = false
)

@Entity(
    tableName = "depenses",
    foreignKeys = [
        ForeignKey(
            entity = ColocataireEntity::class,
            parentColumns = ["id"],
            childColumns = ["payeurId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["payeurId"])]
)
data class DepenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titre: String,
    val montant: Double,
    val payeurId: Long,
    val dateMillis: Long
)