package com.sentiersnature.app.ui.formulaire

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sentiersnature.app.data.Formats
import com.sentiersnature.app.ui.FabriqueViewModels
import com.sentiersnature.app.ui.composants.BarreTitre
import com.sentiersnature.app.ui.composants.SaisieEtoiles
import com.sentiersnature.app.ui.theme.GrisBordure
import com.sentiersnature.app.util.Validation
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Écran 3 — Ajouter / modifier une randonnée. */
@Composable
fun FormulaireScreen(
    onRetour: () -> Unit,
    onEnregistre: (modification: Boolean) -> Unit,
    vm: FormulaireViewModel = viewModel(factory = FabriqueViewModels.Factory)
) {
    val e = vm.erreurs
    LaunchedEffect(vm.accesRefuse) { if (vm.accesRefuse) onRetour() }

    Scaffold(
        topBar = { BarreTitre(if (vm.estModification) "Modifier la randonnée" else "Nouvelle randonnée", onRetour = onRetour) }
    ) { marges ->
        Column(
            Modifier.padding(marges).fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ChoixSentier(vm)

            OutlinedTextField(
                value = vm.nomSortie,
                onValueChange = vm::changerNomSortie,
                label = { Text("Nom de la sortie *") },
                singleLine = true,
                isError = e.nomSortie != null,
                supportingText = { Text(e.nomSortie ?: "${vm.nomSortie.length} / ${Validation.NOM_SORTIE_MAX}") },
                modifier = Modifier.fillMaxWidth()
            )

            ChoixDate(vm)

            OutlinedTextField(
                value = vm.duree,
                onValueChange = vm::changerDuree,
                label = { Text("Durée (minutes) *") },
                singleLine = true,
                isError = e.duree != null,
                supportingText = { Text(e.duree ?: "Entre 1 et ${Validation.DUREE_MAX} minutes" + (vm.duree.toIntOrNull()?.takeIf { it > 0 }?.let { " · ${Formats.duree(it)}" } ?: "")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Appréciation *", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SaisieEtoiles(vm.note, vm::changerNote)
                Spacer(Modifier.weight(1f))
                Text("${vm.note} / 5", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            e.note?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            OutlinedTextField(
                value = vm.commentaire,
                onValueChange = vm::changerCommentaire,
                label = { Text("Note écrite / commentaire (facultatif)") },
                isError = e.commentaire != null,
                supportingText = {
                    Text(
                        e.commentaire ?: "${vm.commentaire.length} / ${Validation.COMMENTAIRE_MAX}",
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )

            SectionEmplacement(vm)

            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRetour, modifier = Modifier.weight(1f).height(52.dp)) { Text("Annuler") }
                Button(
                    onClick = { vm.enregistrer { onEnregistre(vm.estModification) } },
                    enabled = !vm.enregistrementEnCours,
                    modifier = Modifier.weight(1f).height(52.dp)
                ) { Text("Enregistrer") }
            }
            Text(
                "* champ obligatoire",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoixSentier(vm: FormulaireViewModel) {
    val sentiers by vm.sentiers.collectAsState()
    var ouvert by remember { mutableStateOf(false) }
    val choisi = sentiers.firstOrNull { it.id == vm.idSentier }

    ExposedDropdownMenuBox(expanded = ouvert, onExpandedChange = { ouvert = it }) {
        OutlinedTextField(
            value = choisi?.let { "${it.nom} · ${it.parc}" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text("Sentier *") },
            placeholder = { Text("Choisir dans le catalogue") },
            isError = vm.erreurs.sentier != null,
            supportingText = { Text(vm.erreurs.sentier ?: choisi?.let { "${it.difficulte.libelle} · ${Formats.distance(it.distanceKm)} · ${it.region.orEmpty()}" } ?: "") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ouvert) },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
            sentiers.forEach { s ->
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(s.nom, fontWeight = FontWeight.SemiBold)
                            Text("${s.parc} · ${s.difficulte.libelle} · ${Formats.distance(s.distanceKm)}", style = MaterialTheme.typography.bodySmall)
                        }
                    },
                    onClick = { vm.choisirSentier(s); ouvert = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoixDate(vm: FormulaireViewModel) {
    var ouvert by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = vm.date,
        onValueChange = {},
        readOnly = true,
        label = { Text("Date *") },
        isError = vm.erreurs.date != null,
        supportingText = { Text(vm.erreurs.date ?: Formats.date(vm.date)) },
        trailingIcon = {
            IconButton(onClick = { ouvert = true }) { Icon(Icons.Filled.CalendarMonth, contentDescription = "Choisir la date") }
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (ouvert) {
        val finAujourdhui = LocalDate.now().plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val initial = runCatching { LocalDate.parse(vm.date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull()
        val etat = rememberDatePickerState(
            initialSelectedDateMillis = initial,
            // Prévention : impossible de choisir une date future.
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis < finAujourdhui
                override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
            }
        )
        DatePickerDialog(
            onDismissRequest = { ouvert = false },
            confirmButton = {
                TextButton(onClick = {
                    etat.selectedDateMillis?.let {
                        vm.changerDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    ouvert = false
                }) { Text("Choisir") }
            },
            dismissButton = { TextButton(onClick = { ouvert = false }) { Text("Annuler") } }
        ) { DatePicker(state = etat) }
    }
}

/** Emplacement géographique : demande de permission, refus et GPS désactivé gérés. */
@Composable
private fun SectionEmplacement(vm: FormulaireViewModel) {
    val contexte = LocalContext.current

    val demanderPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultats ->
        if (resultats.values.any { it }) vm.obtenirPosition() else vm.permissionRefusee()
    }

    val clicPosition = {
        if (vm.permissionDejaAccordee()) vm.obtenirPosition()
        else demanderPermission.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GrisBordure),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Emplacement géographique (facultatif)", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))

            val lat = vm.latitude
            val lon = vm.longitude
            val (message, couleur) = when (vm.etatPosition) {
                EtatPosition.AUCUNE -> "Aucune position enregistrée." to MaterialTheme.colorScheme.onSurfaceVariant
                EtatPosition.RECHERCHE -> "Recherche de la position…" to MaterialTheme.colorScheme.onSurfaceVariant
                EtatPosition.OBTENUE -> "Position enregistrée : ${if (lat != null && lon != null) Formats.coordonnees(lat, lon) else ""}" to MaterialTheme.colorScheme.primary
                EtatPosition.REFUSEE -> "Permission refusée. La randonnée peut quand même être enregistrée sans emplacement." to MaterialTheme.colorScheme.error
                EtatPosition.GPS_DESACTIVE -> "La localisation de l'appareil est désactivée. Activez-la puis réessayez." to MaterialTheme.colorScheme.error
                EtatPosition.ERREUR -> "Impossible d'obtenir la position. Réessayez." to MaterialTheme.colorScheme.error
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (vm.etatPosition == EtatPosition.RECHERCHE) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(message, color = couleur, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = clicPosition,
                    enabled = vm.etatPosition != EtatPosition.RECHERCHE,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (vm.etatPosition == EtatPosition.OBTENUE) "Actualiser" else "Obtenir ma position")
                }
                if (vm.etatPosition == EtatPosition.OBTENUE) {
                    TextButton(onClick = vm::retirerPosition, modifier = Modifier.heightIn(min = 48.dp)) { Text("Retirer") }
                }
            }

            when (vm.etatPosition) {
                EtatPosition.GPS_DESACTIVE -> TextButton(onClick = {
                    try { contexte.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) } catch (_: ActivityNotFoundException) {}
                }) { Text("Ouvrir les paramètres de localisation") }
                EtatPosition.REFUSEE -> TextButton(onClick = {
                    try {
                        contexte.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", contexte.packageName, null))
                        )
                    } catch (_: ActivityNotFoundException) {}
                }) { Text("Autoriser dans les paramètres") }
                else -> {}
            }
        }
    }
}
