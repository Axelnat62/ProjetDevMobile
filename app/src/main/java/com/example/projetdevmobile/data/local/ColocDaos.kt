package com.example.projetdevmobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupeDao {
    @Query("SELECT * FROM groupes LIMIT 1")
    fun observerGroupe(): Flow<GroupeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enregistrerGroupe(groupe: GroupeEntity): Long

    @Query("SELECT * FROM colocataires ORDER BY nom ASC")
    fun observerColocataires(): Flow<List<ColocataireEntity>>

    @Insert
    suspend fun insererColocataire(colocataire: ColocataireEntity): Long

    @Query("DELETE FROM colocataires WHERE id = :id")
    suspend fun supprimerColocataire(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM colocataires WHERE id = :id)")
    suspend fun colocataireExiste(id: Long): Boolean
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM articles_course ORDER BY achete ASC, id DESC")
    fun observerArticles(): Flow<List<ArticleCourseEntity>>

    @Insert
    suspend fun inserer(article: ArticleCourseEntity): Long

    @Query("UPDATE articles_course SET achete = :achete WHERE id = :id")
    suspend fun changerStatut(id: Long, achete: Boolean)

    @Query("DELETE FROM articles_course WHERE id = :id")
    suspend fun supprimer(id: Long)

    @Query("DELETE FROM articles_course WHERE achete = 1")
    suspend fun supprimerAchetes()
}

@Dao
interface DepenseDao {
    @Query("SELECT * FROM depenses ORDER BY dateMillis DESC, id DESC")
    fun observerDepenses(): Flow<List<DepenseEntity>>

    @Insert
    suspend fun inserer(depense: DepenseEntity): Long

    @Query("DELETE FROM depenses WHERE id = :id")
    suspend fun supprimer(id: Long)
}