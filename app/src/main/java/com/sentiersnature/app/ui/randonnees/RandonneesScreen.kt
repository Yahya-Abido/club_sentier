package com.sentiersnature.app.ui.randonnees

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sentiersnature.app.data.Difficulte
import com.sentiersnature.app.data.Formats
import com.sentiersnature.app.data.RandonneeAvecSentier
import com.sentiersnature.app.ui.CLE_MESSAGE
import com.sentiersnature.app.ui.FabriqueViewModels
import com.sentiersnature.app.ui.composants.Avatar
import com.sentiersnature.app.ui.composants.BarreTitre
import com.sentiersnature.app.ui.composants.Etoiles
import com.sentiersnature.app.ui.composants.PuceDifficulte
import com.sentiersnature.app.ui.theme.GrisBordure
import com.sentiersnature.app.ui.theme.VertForet

/** Écran 2 — Liste des randonnées du profil actif. */
@Composable
fun RandonneesScreen(
    messages: SavedStateHandle,
    onAjouter: () -> Unit,
    onOuvrir: (Long) -> Unit,
    onChangerProfil: () -> Unit,
    vm: RandonneesViewModel = viewModel(factory = FabriqueViewModels.Factory)
) {
    val etat by vm.uiState.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    // Rétroaction : message renvoyé par le formulaire ou l'écran de détails.
    val message by messages.getStateFlow<String?>(CLE_MESSAGE, null).collectAsState()
    LaunchedEffect(message) {
        message?.let {
            messages[CLE_MESSAGE] = null
            snackbar.showSnackbar(it)
        }
    }

    Scaffold(
        topBar = {
            BarreTitre("Mes randonnées", actions = {
                IconButton(onClick = onChangerProfil) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Changer de profil")
                }
            })
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAjouter,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Ajouter") }
            )
        }
    ) { marges ->
        Column(Modifier.padding(marges).fillMaxSize()) {
            OutlinedTextField(
                value = etat.recherche,
                onValueChange = vm::rechercher,
                placeholder = { Text("Rechercher un sentier") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (etat.recherche.isNotEmpty()) {
                        IconButton(onClick = { vm.rechercher("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Effacer la recherche")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp)
            )

            etat.profil?.let { p ->
                Row(Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(p.initiale(), p.photoChemin, 32.dp)
                    Spacer(Modifier.width(8.dp))
                    val n = etat.randonnees.size
                    Text(
                        "${p.prenom} ${p.nom.first()}. · $n randonnée${if (n > 1) "s" else ""} · ${Formats.distance(etat.totalKm)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PuceFiltre("Toutes", etat.filtre == null) { vm.choisirFiltre(null) }
                Difficulte.entries.forEach { d ->
                    PuceFiltre(d.libelle, etat.filtre == d) { vm.choisirFiltre(d) }
                }
            }

            when {
                etat.chargement -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                etat.randonnees.isEmpty() -> EtatVide(etat.filtreActif)
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(etat.randonnees, key = { it.randonnee.id }) { item ->
                        CarteRandonnee(item) { onOuvrir(item.randonnee.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PuceFiltre(texte: String, choisi: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = choisi,
        onClick = onClick,
        label = { Text(texte) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = VertForet,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun EtatVide(filtreActif: Boolean) {
    Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
        Text(
            if (filtreActif) "Aucune randonnée ne correspond à ce filtre."
            else "Aucune randonnée pour l'instant.\nTouchez « Ajouter » pour enregistrer votre première sortie.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CarteRandonnee(item: RandonneeAvecSentier, onClick: () -> Unit) {
    val r = item.randonnee
    val s = item.sentier
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GrisBordure),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    r.nomSortie,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Etoiles(r.note)
            }
            Text(
                "${s.nom} · ${s.parc}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${Formats.date(r.date)} · ${Formats.distance(s.distanceKm)} · ${r.dureeFormatee()}",
                    modifier = Modifier.weight(1f)
                )
                if (r.aUnEmplacement()) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = "Emplacement enregistré",
                        tint = VertForet,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                }
                PuceDifficulte(s.difficulte)
            }
        }
    }
}
