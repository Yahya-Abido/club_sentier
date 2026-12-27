package com.sentiersnature.app.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Niveau d'un membre (cahier des charges, section 7). */
enum class Niveau(val libelle: String) {
    DEBUTANT("Débutant"),
    INTERMEDIAIRE("Intermédiaire"),
    AVANCE("Avancé")
}

/** Difficulté d'un sentier du catalogue. */
enum class Difficulte(val libelle: String) {
    FACILE("Facile"),
    INTERMEDIAIRE("Intermédiaire"),
    DIFFICILE("Difficile")
}

/** Table Profil : un membre du club (compte local). */
@Entity(tableName = "profil")
data class Profil(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idProfil") val id: Long = 0,
    val prenom: String,
    val nom: String,
    val niveau: Niveau,
    /** Date ISO 8601 (AAAA-MM-JJ), SQLite n'ayant pas de type date. */
    val dateCreation: String,
    /** Chemin d'une copie locale de la photo de profil (optionnelle). */
    val photoChemin: String? = null
) {
    fun nomComplet(): String = "$prenom $nom"
    fun initiale(): String = prenom.firstOrNull()?.uppercase() ?: "?"
}

/** Table Sentier : catalogue préchargé au premier lancement. */
@Entity(tableName = "sentier")
data class Sentier(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idSentier") val id: Long = 0,
    val nom: String,
    val parc: String,
    val region: String?,
    val distanceKm: Double,
    val difficulte: Difficulte
)

/**
 * Table Randonnee : une sortie d'un profil sur un sentier.
 * La suppression d'un profil supprime ses randonnées (CASCADE).
 */
@Entity(
    tableName = "randonnee",
    foreignKeys = [
        ForeignKey(
            entity = Profil::class,
            parentColumns = ["idProfil"],
            childColumns = ["idProfil"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Sentier::class,
            parentColumns = ["idSentier"],
            childColumns = ["idSentier"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("idProfil"), Index("idSentier")]
)
data class Randonnee(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "idRandonnee") val id: Long = 0,
    val idProfil: Long,
    val idSentier: Long,
    /** Nom donné à la sortie par le membre. */
    val nomSortie: String,
    /** Date ISO 8601 (AAAA-MM-JJ). */
    val date: String,
    val dureeMinutes: Int,
    /** Appréciation de 1 à 5. */
    val note: Int,
    /** Note écrite (commentaire), facultative, 300 caractères max. */
    val commentaire: String?,
    /** Emplacement géographique (null si la position n'a pas été obtenue). */
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    fun dureeFormatee(): String = Formats.duree(dureeMinutes)
    fun aUnEmplacement(): Boolean = latitude != null && longitude != null
}

/** Randonnée accompagnée de son sentier (relation N:1). */
data class RandonneeAvecSentier(
    @Embedded val randonnee: Randonnee,
    @Relation(parentColumn = "idSentier", entityColumn = "idSentier")
    val sentier: Sentier
)
