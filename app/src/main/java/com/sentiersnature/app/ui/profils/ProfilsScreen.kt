package com.sentiersnature.app.ui.profils

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sentiersnature.app.data.Niveau
import com.sentiersnature.app.data.Profil
import com.sentiersnature.app.ui.FabriqueViewModels
import com.sentiersnature.app.ui.composants.Avatar
import com.sentiersnature.app.ui.composants.BarreTitre
import com.sentiersnature.app.ui.theme.GrisBordure
import com.sentiersnature.app.util.Validation

/** Écran 1 — Accès / choix du profil. */
@Composable
fun ProfilsScreen(
    onProfilChoisi: (Long) -> Unit,
    vm: ProfilsViewModel = viewModel(factory = FabriqueViewModels.Factory)
) {
    val profils by vm.profils.collectAsState()
    var dialogueCreation by remember { mutableStateOf(false) }
    var aSupprimer by remember { mutableStateOf<Profil?>(null) }

    Scaffold(
        topBar = { BarreTitre("Club Sentiers Nature") },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { dialogueCreation = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nouveau profil") }
            )
        }
    ) { marges ->
        Column(Modifier.padding(marges).fillMaxSize()) {
            Text(
                "Qui randonne aujourd'hui ?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )
            Text(
                "Touchez votre profil pour voir vos randonnées. Appui long pour le supprimer.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            when {
                profils == null -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                profils!!.isEmpty() -> EtatVide()
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(profils!!, key = { it.id }) { profil ->
                        CarteProfil(profil, onClick = { onProfilChoisi(profil.id) }, onLongClick = { aSupprimer = profil })
                    }
                }
            }
        }
    }

    if (dialogueCreation) {
        DialogueNouveauProfil(
            vm = vm,
            onFermer = { dialogueCreation = false },
            onCree = { id -> dialogueCreation = false; onProfilChoisi(id) }
        )
    }

    aSupprimer?.let { profil ->
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text("Supprimer le profil ?") },
            text = { Text("Le profil de ${profil.nomComplet()} et toutes ses randonnées seront supprimés définitivement.") },
            confirmButton = {
                TextButton(onClick = { vm.supprimer(profil); aSupprimer = null }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { aSupprimer = null }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun EtatVide() {
    Box(Modifier.fillMaxSize().padding(32.dp), Alignment.Center) {
        Text(
            "Aucun profil pour l'instant.\nTouchez « Nouveau profil » pour créer le vôtre.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CarteProfil(profil: Profil, onClick: () -> Unit, onLongClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GrisBordure),
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(profil.initiale(), profil.photoChemin, 52.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(profil.nomComplet(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(profil.niveau.libelle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Boîte de dialogue de création : prénom, nom, niveau, photo optionnelle. */
@Composable
private fun DialogueNouveauProfil(vm: ProfilsViewModel, onFermer: () -> Unit, onCree: (Long) -> Unit) {
    var prenom by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }
    var niveau by remember { mutableStateOf(Niveau.DEBUTANT) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var erreurs by remember { mutableStateOf(ErreursProfil()) }
    var enCours by remember { mutableStateOf(false) }

    // Sélecteur de photos du système : aucune permission requise.
    val choisirPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photo = uri
    }

    AlertDialog(
        onDismissRequest = onFermer,
        title = { Text("Nouveau profil") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = prenom,
                    onValueChange = { if (it.length <= Validation.NOM_MAX) prenom = it; erreurs = erreurs.copy(prenom = null) },
                    label = { Text("Prénom *") },
                    singleLine = true,
                    isError = erreurs.prenom != null,
                    supportingText = { erreurs.prenom?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nom,
                    onValueChange = { if (it.length <= Validation.NOM_MAX) nom = it; erreurs = erreurs.copy(nom = null) },
                    label = { Text("Nom *") },
                    singleLine = true,
                    isError = erreurs.nom != null,
                    supportingText = { erreurs.nom?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Niveau *", fontWeight = FontWeight.SemiBold)
                Niveau.entries.forEach { n ->
                    Row(
                        Modifier.fillMaxWidth().height(48.dp)
                            .selectable(selected = niveau == n, onClick = { niveau = n }, role = Role.RadioButton),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = niveau == n, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(n.libelle)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { choisirPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photo == null) "Ajouter une photo (facultatif)" else "Photo choisie ✓ — changer")
                }
                Text(
                    "* champ obligatoire",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !enCours,
                onClick = {
                    erreurs = vm.creer(prenom, nom, niveau, photo) { id -> onCree(id) }
                    if (erreurs.aucune) enCours = true
                }
            ) { Text("Créer") }
        },
        dismissButton = { TextButton(onClick = onFermer) { Text("Annuler") } }
    )
}
