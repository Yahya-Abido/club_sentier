package com.sentiersnature.app.ui.profils

import android.app.Application
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentiersnature.app.data.Niveau
import com.sentiersnature.app.data.Profil
import com.sentiersnature.app.data.ProfilRepository
import com.sentiersnature.app.util.Photos
import com.sentiersnature.app.util.Validation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Erreurs du formulaire de création de profil (null = champ valide). */
data class ErreursProfil(val prenom: String? = null, val nom: String? = null) {
    val aucune get() = prenom == null && nom == null
}

class ProfilsViewModel(
    private val app: Application,
    private val repository: ProfilRepository
) : ViewModel() {

    /** Liste observée : se met à jour seule après une création. */
    val profils: StateFlow<List<Profil>?> = repository.profils
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun valider(prenom: String, nom: String) = ErreursProfil(
        prenom = Validation.nomPersonne(prenom, "prénom"),
        nom = Validation.nomPersonne(nom, "nom")
    )

    /**
     * Crée le profil si les champs sont valides.
     * La photo (optionnelle) est copiée dans le stockage privé de l'application.
     */
    fun creer(prenom: String, nom: String, niveau: Niveau, photo: Uri?, onCree: (Long) -> Unit): ErreursProfil {
        val erreurs = valider(prenom, nom)
        if (!erreurs.aucune) return erreurs
        viewModelScope.launch {
            val chemin = photo?.let { withContext(Dispatchers.IO) { Photos.copierPhotoProfil(app, it) } }
            val id = repository.creer(
                Profil(
                    prenom = prenom.trim(),
                    nom = nom.trim(),
                    niveau = niveau,
                    dateCreation = LocalDate.now().toString(),
                    photoChemin = chemin
                )
            )
            onCree(id)
        }
        return erreurs
    }

    /** Supprime un profil ; ses randonnées sont supprimées en cascade par Room. */
    fun supprimer(profil: Profil) {
        viewModelScope.launch {
            repository.supprimer(profil)
            Photos.supprimer(profil.photoChemin)
        }
    }
}
