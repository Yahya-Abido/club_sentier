package com.sentiersnature.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentiersnature.app.data.Profil
import com.sentiersnature.app.data.ProfilRepository
import com.sentiersnature.app.data.RandonneeAvecSentier
import com.sentiersnature.app.data.RandonneeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val chargement: Boolean = true,
    val item: RandonneeAvecSentier? = null,
    val profil: Profil? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    etat: SavedStateHandle,
    private val repository: RandonneeRepository,
    profilRepository: ProfilRepository
) : ViewModel() {

    private val idRandonnee: Long = checkNotNull(etat["idRandonnee"])

    /** Observé : l'écran se met à jour après une modification. */
    val uiState: StateFlow<DetailUiState> = repository.randonnee(idRandonnee)
        .flatMapLatest { item ->
            if (item == null) flowOf(DetailUiState(chargement = false))
            else profilRepository.profil(item.randonnee.idProfil).map { DetailUiState(false, item, it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    /** Supprime la randonnée de la base puis prévient l'écran. */
    fun supprimer(onSupprime: () -> Unit) {
        val r = uiState.value.item?.randonnee ?: return
        viewModelScope.launch {
            repository.supprimer(r)
            onSupprime()
        }
    }
}
