package com.sentiersnature.app.ui.randonnees

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentiersnature.app.data.Difficulte
import com.sentiersnature.app.data.Profil
import com.sentiersnature.app.data.ProfilRepository
import com.sentiersnature.app.data.RandonneeAvecSentier
import com.sentiersnature.app.data.RandonneeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/** État de l'écran Liste. */
data class ListeUiState(
    val profil: Profil? = null,
    val randonnees: List<RandonneeAvecSentier> = emptyList(),
    val filtre: Difficulte? = null,
    val recherche: String = "",
    val chargement: Boolean = true
) {
    val totalKm: Double get() = randonnees.sumOf { it.sentier.distanceKm }
    val filtreActif: Boolean get() = filtre != null || recherche.isNotBlank()
}

@OptIn(ExperimentalCoroutinesApi::class)
class RandonneesViewModel(
    etat: SavedStateHandle,
    private val repository: RandonneeRepository,
    profilRepository: ProfilRepository
) : ViewModel() {

    /** Identifiant du profil actif, reçu par la navigation. */
    private val idProfil: Long = checkNotNull(etat["idProfil"])

    private val filtre = MutableStateFlow<Difficulte?>(null)
    private val recherche = MutableStateFlow("")

    /**
     * La requête Room est relancée à chaque changement de filtre ou de recherche.
     * Comme Room retourne un Flow, la liste se met aussi à jour seule après un ajout,
     * une modification ou une suppression.
     */
    private val randonnees = combine(filtre, recherche) { f, r -> f to r }
        .flatMapLatest { (f, r) -> repository.randonneesDuProfil(idProfil, f, r) }

    val uiState: StateFlow<ListeUiState> = combine(
        profilRepository.profil(idProfil), randonnees, filtre, recherche
    ) { profil, liste, f, r ->
        ListeUiState(profil, liste, f, r, chargement = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListeUiState())

    fun choisirFiltre(d: Difficulte?) { filtre.value = d }
    fun rechercher(texte: String) { recherche.value = texte.take(60) }
}
