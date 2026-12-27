package com.sentiersnature.app.ui.composants

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sentiersnature.app.data.Difficulte
import com.sentiersnature.app.ui.theme.Or
import com.sentiersnature.app.ui.theme.VertForet
import com.sentiersnature.app.ui.theme.VertPale
import com.sentiersnature.app.util.Photos

/** Barre de titre commune à tous les écrans (cohérence visuelle). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarreTitre(
    titre: String,
    onRetour: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = { Text(titre, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (onRetour != null) {
                IconButton(onClick = onRetour) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = VertForet,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

/** Affichage en lecture seule d'une appréciation sur 5. */
@Composable
fun Etoiles(note: Int, taille: Dp = 18.dp) {
    Row(Modifier.semantics { contentDescription = "Appréciation $note sur 5" }) {
        for (i in 1..5) {
            Icon(
                if (i <= note) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = Or,
                modifier = Modifier.size(taille)
            )
        }
    }
}

/** Saisie de l'appréciation : 5 étoiles touchables (cibles de 48 dp). */
@Composable
fun SaisieEtoiles(note: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            IconButton(onClick = { onChange(i) }, modifier = Modifier.size(48.dp)) {
                Icon(
                    if (i <= note) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = "$i étoile${if (i > 1) "s" else ""}",
                    tint = Or,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}

/** Pastille de difficulté. */
@Composable
fun PuceDifficulte(difficulte: Difficulte) {
    Text(
        difficulte.libelle,
        color = VertForet,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(VertPale)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

/** Avatar du profil : photo si disponible, sinon l'initiale. */
@Composable
fun Avatar(initiale: String, photoChemin: String?, taille: Dp = 48.dp) {
    val image = remember(photoChemin) { photoChemin?.let { Photos.chargerMiniature(it) } }
    Box(
        Modifier.size(taille).clip(CircleShape).background(VertForet),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Photo de profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(taille)
            )
        } else {
            Text(initiale, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
    }
}
