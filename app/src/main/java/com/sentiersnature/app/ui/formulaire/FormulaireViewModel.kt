package com.sentiersnature.app.ui.formulaire

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentiersnature.app.data.Randonnee
import com.sentiersnature.app.data.RandonneeRepository
import com.sentiersnature.app.data.Sentier
import com.sentiersnature.app.data.SentierRepository
import com.sentiersnature.app.util.Localisation
import com.sentiersnature.app.util.ResultatPosition
import com.sentiersnature.app.util.Validation
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Erreurs affichées sous chaque champ (null = valide). */
data class ErreursFormulaire(
    val sentier: String? = null,
    val nomSortie: String? = null,
    val date: String? = null,
    val duree: String? = null,
    val note: String? = null,
    val commentaire: String? = null
) {
    val aucune get() = listOf(sentier, nomSortie, date, duree, note, commentaire).all { it == null }
}

/** État de la géolocalisation affiché à l'utilisateur. */
enum class EtatPosition { AUCUNE, RECHERCHE, OBTENUE, REFUSEE, GPS_DESACTIVE, ERREUR }

class FormulaireViewModel(
    etat: SavedStateHandle,
    private val repository: RandonneeRepository,
    sentierRepository: SentierRepository,
    private val localisation: Localisation
) : ViewModel() {

    private val idProfil: Long = checkNotNull(etat["idProfil"])
    private val idRandonnee: Long = etat["idRandonnee"] ?: -1L
    val estModification: Boolean = idRandonnee > 0

    val sentiers: StateFlow<List<Sentier>> = sentierRepository.sentiers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Champs du formulaire (état Compose observable).
    var idSentier by mutableStateOf<Long?>(null); private set
    var nomSortie by mutableStateOf("")
    var date by mutableStateOf(LocalDate.now().toString()); private set
    var duree by mutableStateOf("")
    var note by mutableStateOf(0); private set
    var commentaire by mutableStateOf(""); private set
    var latitude by mutableStateOf<Double?>(null); private set
    var longitude by mutableStateOf<Double?>(null); private set
    var etatPosition by mutableStateOf(EtatPosition.AUCUNE); private set
    var erreurs by mutableStateOf(ErreursFormulaire()); private set
    var enregistrementEnCours by mutableStateOf(false); private set
    var accesRefuse by mutableStateOf(false); private set

    init {
        if (estModification) chargerRandonnee()
    }

    /** Préremplit le formulaire en mode modification. */
    private fun chargerRandonnee() = viewModelScope.launch {
        val r = repository.randonneeUneFois(idRandonnee)
        // Sécurité : un membre ne peut modifier que ses propres sorties.
        if (r == null || r.idProfil != idProfil) {
            accesRefuse = true
            return@launch
        }
        idSentier = r.idSentier
        nomSortie = r.nomSortie
        date = r.date
        duree = r.dureeMinutes.toString()
        note = r.note
        commentaire = r.commentaire.orEmpty()
        latitude = r.latitude
        longitude = r.longitude
        if (r.aUnEmplacement()) etatPosition = EtatPosition.OBTENUE
    }

    fun choisirSentier(s: Sentier) {
        // Si le nom de la sortie est vide ou était le nom de l'ancien sentier, on le remplace.
        val ancien = sentiers.value.firstOrNull { it.id == idSentier }?.nom
        if (nomSortie.isBlank() || nomSortie == ancien) nomSortie = s.nom
        idSentier = s.id
        erreurs = erreurs.copy(sentier = null, nomSortie = null)
    }

    fun changerNomSortie(v: String) { nomSortie = v.take(Validation.NOM_SORTIE_MAX); erreurs = erreurs.copy(nomSortie = null) }
    fun changerDate(d: LocalDate) { date = d.toString(); erreurs = erreurs.copy(date = null) }
    fun changerDuree(v: String) { duree = v.filter { it.isDigit() }.take(4); erreurs = erreurs.copy(duree = null) }
    fun changerNote(n: Int) { note = n; erreurs = erreurs.copy(note = null) }
    fun changerCommentaire(v: String) { commentaire = v.take(Validation.COMMENTAIRE_MAX); erreurs = erreurs.copy(commentaire = null) }

    /** Appelée après que la permission a été accordée. */
    fun obtenirPosition() {
        etatPosition = EtatPosition.RECHERCHE
        viewModelScope.launch {
            etatPosition = when (val res = localisation.positionActuelle()) {
                is ResultatPosition.Succes -> {
                    latitude = res.latitude
                    longitude = res.longitude
                    EtatPosition.OBTENUE
                }
                ResultatPosition.PermissionRefusee -> EtatPosition.REFUSEE
                ResultatPosition.GpsDesactive -> EtatPosition.GPS_DESACTIVE
                is ResultatPosition.Erreur -> EtatPosition.ERREUR
            }
        }
    }

    fun permissionRefusee() { etatPosition = EtatPosition.REFUSEE }

    fun retirerPosition() {
        latitude = null
        longitude = null
        etatPosition = EtatPosition.AUCUNE
    }

    fun permissionDejaAccordee() = localisation.permissionAccordee()

    /** Valide tous les champs puis enregistre dans Room. */
    fun enregistrer(onSucces: () -> Unit) {
        val e = ErreursFormulaire(
            sentier = Validation.sentier(idSentier),
            nomSortie = Validation.nomSortie(nomSortie),
            date = Validation.date(date),
            duree = Validation.duree(duree),
            note = Validation.note(note),
            commentaire = Validation.commentaire(commentaire)
        )
        erreurs = e
        if (!e.aucune || enregistrementEnCours) return

        enregistrementEnCours = true
        val randonnee = Randonnee(
            id = if (estModification) idRandonnee else 0,
            idProfil = idProfil,
            idSentier = idSentier!!,
            nomSortie = nomSortie.trim(),
            date = date,
            dureeMinutes = duree.trim().toInt(),
            note = note,
            commentaire = commentaire.trim().ifEmpty { null },
            latitude = latitude,
            longitude = longitude
        )
        viewModelScope.launch {
            try {
                if (estModification) repository.modifier(randonnee) else repository.ajouter(randonnee)
                onSucces()
            } catch (ex: Exception) {
                erreurs = erreurs.copy(nomSortie = "Erreur lors de l'enregistrement. Réessayez.")
            } finally {
                enregistrementEnCours = false
            }
        }
    }
}
