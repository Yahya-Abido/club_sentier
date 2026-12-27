package com.sentiersnature.app.data

import kotlinx.coroutines.flow.Flow

/** Point d'accès unique aux profils (cache Room aux ViewModels). */
class ProfilRepository(private val dao: ProfilDao) {
    val profils: Flow<List<Profil>> = dao.tous()
    fun profil(id: Long): Flow<Profil?> = dao.parId(id)
    suspend fun creer(profil: Profil): Long = dao.inserer(profil)
    suspend fun supprimer(profil: Profil) = dao.supprimer(profil)
}

class SentierRepository(private val dao: SentierDao) {
    val sentiers: Flow<List<Sentier>> = dao.tous()
}

class RandonneeRepository(private val dao: RandonneeDao) {
    fun randonneesDuProfil(idProfil: Long, difficulte: Difficulte?, recherche: String) =
        dao.duProfil(idProfil, difficulte?.name, recherche.trim())

    fun randonnee(id: Long): Flow<RandonneeAvecSentier?> = dao.parId(id)
    suspend fun randonneeUneFois(id: Long): Randonnee? = dao.parIdUneFois(id)
    suspend fun ajouter(r: Randonnee): Long = dao.inserer(r)
    suspend fun modifier(r: Randonnee) = dao.modifier(r)
    suspend fun supprimer(r: Randonnee) = dao.supprimer(r)
}
