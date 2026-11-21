package com.example.projetdevmobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupeDao {
    @Query("SELECT * FROM groupes ORDER BY id DESC")
    fun observerGroupes(): Flow<List<GroupeEntity>>

    @Query("SELECT * FROM groupes WHERE id = :groupeId")
    fun observerGroupeParId(groupeId: Long): Flow<GroupeEntity?>

    @Insert
    suspend fun insererGroupe(groupe: GroupeEntity): Long

    @Query("DELETE FROM groupes WHERE id = :groupeId")
    suspend fun supprimerGroupe(groupeId: Long)

    @Query("SELECT * FROM colocataires WHERE groupeId = :groupeId ORDER BY nom ASC")
    fun observerColocataires(groupeId: Long): Flow<List<ColocataireEntity>>

    @Insert
    suspend fun insererColocataire(colocataire: ColocataireEntity): Long

    @Query("DELETE FROM colocataires WHERE id = :id")
    suspend fun supprimerColocataire(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM colocataires WHERE id = :id)")
    suspend fun colocataireExiste(id: Long): Boolean
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM articles_course WHERE groupeId = :groupeId ORDER BY achete ASC, id DESC")
    fun observerArticles(groupeId: Long): Flow<List<ArticleCourseEntity>>

    @Insert
    suspend fun inserer(article: ArticleCourseEntity): Long

    @Query("UPDATE articles_course SET achete = :achete WHERE id = :id")
    suspend fun changerStatut(id: Long, achete: Boolean)

    @Query("DELETE FROM articles_course WHERE id = :id")
    suspend fun supprimer(id: Long)

    @Query("DELETE FROM articles_course WHERE groupeId = :groupeId AND achete = 1")
    suspend fun supprimerAchetes(groupeId: Long)
}

@Dao
interface DepenseDao {
    @Query("SELECT * FROM depenses WHERE groupeId = :groupeId ORDER BY dateMillis DESC, id DESC")
    fun observerDepenses(groupeId: Long): Flow<List<DepenseEntity>>

    @Insert
    suspend fun inserer(depense: DepenseEntity): Long

    @Query("DELETE FROM depenses WHERE id = :id")
    suspend fun supprimer(id: Long)
}