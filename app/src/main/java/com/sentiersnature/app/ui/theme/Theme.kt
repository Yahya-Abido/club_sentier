package com.sentiersnature.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VertForet = Color(0xFF2F5D50)
val VertPale = Color(0xFFE3EFEA)
val Or = Color(0xFFC98A1B)
val GrisTexte = Color(0xFF5F6B70)
val GrisBordure = Color(0xFFCBD5D8)
val Erreur = Color(0xFFB3261E)

private val Couleurs = lightColorScheme(
    primary = VertForet,
    onPrimary = Color.White,
    primaryContainer = VertPale,
    onPrimaryContainer = VertForet,
    secondary = Or,
    background = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF1C2427),
    onSurfaceVariant = GrisTexte,
    outline = GrisBordure,
    error = Erreur
)

@Composable
fun SentiersTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Couleurs, content = content)
}
