package com.sentiersnature.app.util

import java.time.LocalDate

/**
 * Règles de validation (cahier des charges, section 4.3).
 * Fonctions pures : aucune dépendance Android, testées par ValidationTest.
 */
object Validation {
    const val NOM_MAX = 40
    const val NOM_SORTIE_MAX = 60
    const val COMMENTAIRE_MAX = 300
    const val DUREE_MIN = 1
    const val DUREE_MAX = 1440

    /** Retourne un message d'erreur, ou null si le prénom/nom est valide. */
    fun nomPersonne(valeur: String, champ: String): String? {
        val v = valeur.trim()
        return when {
            v.isEmpty() -> "Le $champ est obligatoire."
            v.length > NOM_MAX -> "Le $champ doit contenir au plus $NOM_MAX caractères."
            else -> null
        }
    }

    fun nomSortie(valeur: String): String? {
        val v = valeur.trim()
        return when {
            v.isEmpty() -> "Le nom de la sortie est obligatoire."
            v.length > NOM_SORTIE_MAX -> "Le nom doit contenir au plus $NOM_SORTIE_MAX caractères."
            else -> null
        }
    }

    fun sentier(idSentier: Long?): String? =
        if (idSentier == null) "Choisissez un sentier." else null

    fun date(iso: String, aujourdhui: LocalDate = LocalDate.now()): String? {
        if (iso.isBlank()) return "La date est obligatoire."
        val d = try { LocalDate.parse(iso) } catch (e: Exception) { return "Date invalide." }
        return if (d.isAfter(aujourdhui)) "La date ne peut pas être dans le futur." else null
    }

    fun duree(texte: String): String? {
        val t = texte.trim()
        if (t.isEmpty()) return "La durée est obligatoire."
        val n = t.toIntOrNull() ?: return "La durée doit être un nombre entier."
        return when {
            n < DUREE_MIN -> "La durée doit être supérieure à 0."
            n > DUREE_MAX -> "La durée ne peut pas dépasser $DUREE_MAX minutes (24 h)."
            else -> null
        }
    }

    fun note(note: Int): String? =
        if (note !in 1..5) "Choisissez une appréciation de 1 à 5 étoiles." else null

    fun commentaire(texte: String): String? =
        if (texte.length > COMMENTAIRE_MAX) "Le commentaire doit contenir au plus $COMMENTAIRE_MAX caractères." else null
}
