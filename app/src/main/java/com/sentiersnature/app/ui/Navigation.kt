package com.sentiersnature.app.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sentiersnature.app.ui.detail.DetailScreen
import com.sentiersnature.app.ui.formulaire.FormulaireScreen
import com.sentiersnature.app.ui.profils.ProfilsScreen
import com.sentiersnature.app.ui.randonnees.RandonneesScreen

/** Routes de l'application (cahier des charges, section 8.2). */
object Routes {
    const val PROFILS = "profils"
    const val RANDONNEES = "randonnees/{idProfil}"
    const val FORMULAIRE = "formulaire/{idProfil}?idRandonnee={idRandonnee}"
    const val DETAIL = "detail/{idRandonnee}"

    fun randonnees(idProfil: Long) = "randonnees/$idProfil"
    fun ajout(idProfil: Long) = "formulaire/$idProfil"
    fun modification(idProfil: Long, idRandonnee: Long) = "formulaire/$idProfil?idRandonnee=$idRandonnee"
    fun detail(idRandonnee: Long) = "detail/$idRandonnee"
}

/** Clé utilisée pour renvoyer un message de confirmation à l'écran précédent. */
const val CLE_MESSAGE = "message"

private fun NavHostController.retourAvecMessage(message: String) {
    previousBackStackEntry?.savedStateHandle?.set(CLE_MESSAGE, message)
    popBackStack()
}

@Composable
fun Navigation() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.PROFILS) {

        composable(Routes.PROFILS) {
            ProfilsScreen(onProfilChoisi = { id -> nav.navigate(Routes.randonnees(id)) })
        }

        composable(
            Routes.RANDONNEES,
            arguments = listOf(navArgument("idProfil") { type = NavType.LongType })
        ) { entree ->
            val idProfil = entree.arguments?.getLong("idProfil") ?: 0L
            RandonneesScreen(
                messages = entree.savedStateHandle,
                onAjouter = { nav.navigate(Routes.ajout(idProfil)) },
                onOuvrir = { idRando -> nav.navigate(Routes.detail(idRando)) },
                onChangerProfil = { nav.popBackStack(Routes.PROFILS, inclusive = false) }
            )
        }

        composable(
            Routes.FORMULAIRE,
            arguments = listOf(
                navArgument("idProfil") { type = NavType.LongType },
                navArgument("idRandonnee") { type = NavType.LongType; defaultValue = -1L }
            )
        ) {
            FormulaireScreen(
                onRetour = { nav.popBackStack() },
                onEnregistre = { modification ->
                    nav.retourAvecMessage(if (modification) "Randonnée modifiée" else "Randonnée ajoutée")
                }
            )
        }

        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("idRandonnee") { type = NavType.LongType })
        ) { entree ->
            DetailScreen(
                messages = entree.savedStateHandle,
                onRetour = { nav.popBackStack() },
                onModifier = { idProfil, idRando -> nav.navigate(Routes.modification(idProfil, idRando)) },
                onSupprime = { nav.retourAvecMessage("Randonnée supprimée") }
            )
        }
    }
}
