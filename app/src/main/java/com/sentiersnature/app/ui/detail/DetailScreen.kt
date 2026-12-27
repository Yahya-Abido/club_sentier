package com.sentiersnature.app.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sentiersnature.app.data.Formats
import com.sentiersnature.app.ui.CLE_MESSAGE
import com.sentiersnature.app.ui.FabriqueViewModels
import com.sentiersnature.app.ui.composants.BarreTitre
import com.sentiersnature.app.ui.composants.Etoiles
import com.sentiersnature.app.ui.composants.PuceDifficulte
import com.sentiersnature.app.ui.theme.GrisBordure

/** Écran 4 — Détails d'une randonnée. */
@Composable
fun DetailScreen(
    messages: SavedStateHandle,
    onRetour: () -> Unit,
    onModifier: (idProfil: Long, idRandonnee: Long) -> Unit,
    onSupprime: () -> Unit,
    vm: DetailViewModel = viewModel(factory = FabriqueViewModels.Factory)
) {
    val etat by vm.uiState.collectAsState()
    var confirmer by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val contexte = LocalContext.current

    val message by messages.getStateFlow<String?>(CLE_MESSAGE, null).collectAsState()
    LaunchedEffect(message) {
        message?.let { messages[CLE_MESSAGE] = null; snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = { BarreTitre("Détails de la randonnée", onRetour = onRetour) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { marges ->
        val item = etat.item
        when {
            etat.chargement -> Box(Modifier.padding(marges).fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            item == null -> Box(Modifier.padding(marges).fillMaxSize().padding(32.dp), Alignment.Center) {
                Text("Cette randonnée n'existe plus.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                val r = item.randonnee
                val s = item.sentier
                Column(
                    Modifier.padding(marges).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
                ) {
                    Text(r.nomSortie, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Text("${s.nom} · ${s.parc}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Etoiles(r.note, taille = 24.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("${r.note} / 5")
                        Spacer(Modifier.weight(1f))
                        PuceDifficulte(s.difficulte)
                    }
                    Spacer(Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GrisBordure),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Ligne("Date", Formats.date(r.date))
                            Ligne("Distance", Formats.distance(s.distanceKm))
                            Ligne("Durée", r.dureeFormatee())
                            Ligne("Parc", s.parc)
                            Ligne("Région", s.region ?: "—")
                            Ligne("Randonneur", etat.profil?.nomComplet() ?: "—")
                            Ligne(
                                "Emplacement",
                                if (r.latitude != null && r.longitude != null) Formats.coordonnees(r.latitude, r.longitude)
                                else "Non enregistré",
                                dernier = true
                            )
                        }
                    }

                    if (r.latitude != null && r.longitude != null) {
                        OutlinedButton(
                            onClick = {
                                val uri = Uri.parse("geo:${r.latitude},${r.longitude}?q=${r.latitude},${r.longitude}(${Uri.encode(r.nomSortie)})")
                                try { contexte.startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: ActivityNotFoundException) {}
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Voir sur la carte")
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Note écrite", fontWeight = FontWeight.SemiBold)
                    Text(
                        r.commentaire ?: "Aucun commentaire.",
                        color = if (r.commentaire == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Row(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { onModifier(r.idProfil, r.id) },
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Modifier")
                        }
                        Button(
                            onClick = { confirmer = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f).height(52.dp)
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }

    if (confirmer) {
        AlertDialog(
            onDismissRequest = { confirmer = false },
            title = { Text("Supprimer la randonnée ?") },
            text = { Text("Cette action est irréversible : la randonnée sera retirée de votre historique.") },
            confirmButton = {
                TextButton(onClick = { confirmer = false; vm.supprimer(onSupprime) }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { confirmer = false }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun Ligne(libelle: String, valeur: String, dernier: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(libelle, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(120.dp))
        Text(valeur, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
    }
    if (!dernier) HorizontalDivider(color = GrisBordure)
}
