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

@Entity(
    tableName = "colocataires",
    foreignKeys = [
        ForeignKey(
            entity = GroupeEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupeId"])]
)
data class ColocataireEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupeId: Long,
    val nom: String
)

@Entity(
    tableName = "articles_course",
    foreignKeys = [
        ForeignKey(
            entity = GroupeEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupeId"])]
)
data class ArticleCourseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupeId: Long,
    val nom: String,
    val achete: Boolean = false
)

@Entity(
    tableName = "depenses",
    foreignKeys = [
        ForeignKey(
            entity = GroupeEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ColocataireEntity::class,
            parentColumns = ["id"],
            childColumns = ["payeurId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupeId"]), Index(value = ["payeurId"])]
)
data class DepenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupeId: Long,
    val titre: String,
    val montant: Double,
    val payeurId: Long,
    val dateMillis: Long
)

@Entity(
    tableName = "taches",
    foreignKeys = [
        ForeignKey(
            entity = GroupeEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ColocataireEntity::class,
            parentColumns = ["id"],
            childColumns = ["assigneId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["groupeId"]), Index(value = ["assigneId"])]
)
data class TacheEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupeId: Long,
    val titre: String,
    val assigneId: Long?,
    val echeanceMillis: Long,
    val recurrente: Boolean,
    val faite: Boolean = false
)

@Entity(
    tableName = "evenements",
    foreignKeys = [
        ForeignKey(
            entity = GroupeEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["groupeId"])]
)
data class EvenementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val groupeId: Long,
    val titre: String,
    val dateMillis: Long,
    val description: String
)
