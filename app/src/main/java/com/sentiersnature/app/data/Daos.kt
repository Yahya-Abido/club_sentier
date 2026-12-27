package com.sentiersnature.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/* Toutes les requêtes sont paramétrées (:param) : aucune concaténation de saisie utilisateur. */

@Dao
interface ProfilDao {
    @Query("SELECT * FROM profil ORDER BY prenom COLLATE NOCASE, nom COLLATE NOCASE")
    fun tous(): Flow<List<Profil>>

    @Query("SELECT * FROM profil WHERE idProfil = :id")
    fun parId(id: Long): Flow<Profil?>

    @Insert
    suspend fun inserer(profil: Profil): Long

    @Delete
    suspend fun supprimer(profil: Profil)
}

@Dao
interface SentierDao {
    @Query("SELECT * FROM sentier ORDER BY nom COLLATE NOCASE")
    fun tous(): Flow<List<Sentier>>

    @Insert
    suspend fun insererTous(sentiers: List<Sentier>)

    @Query("SELECT COUNT(*) FROM sentier")
    suspend fun compter(): Int
}

@Dao
interface RandonneeDao {
    /**
     * Randonnées d'UN profil seulement (séparation des membres),
     * avec filtre de difficulté facultatif et recherche par nom.
     */
    @Transaction
    @Query(
        """
        SELECT r.* FROM randonnee r
        INNER JOIN sentier s ON s.idSentier = r.idSentier
        WHERE r.idProfil = :idProfil
          AND (:difficulte IS NULL OR s.difficulte = :difficulte)
          AND (s.nom LIKE '%' || :recherche || '%' OR r.nomSortie LIKE '%' || :recherche || '%')
        ORDER BY r.date DESC, r.idRandonnee DESC
        """
    )
    fun duProfil(idProfil: Long, difficulte: String?, recherche: String): Flow<List<RandonneeAvecSentier>>

    @Transaction
    @Query("SELECT * FROM randonnee WHERE idRandonnee = :id")
    fun parId(id: Long): Flow<RandonneeAvecSentier?>

    @Query("SELECT * FROM randonnee WHERE idRandonnee = :id")
    suspend fun parIdUneFois(id: Long): Randonnee?

    @Insert
    suspend fun inserer(randonnee: Randonnee): Long

    @Update
    suspend fun modifier(randonnee: Randonnee)

    @Delete
    suspend fun supprimer(randonnee: Randonnee)
}
