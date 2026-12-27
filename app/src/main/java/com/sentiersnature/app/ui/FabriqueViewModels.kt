package com.sentiersnature.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sentiersnature.app.SentiersApp
import com.sentiersnature.app.ui.detail.DetailViewModel
import com.sentiersnature.app.ui.formulaire.FormulaireViewModel
import com.sentiersnature.app.ui.profils.ProfilsViewModel
import com.sentiersnature.app.ui.randonnees.RandonneesViewModel

/** Fabrique unique : injecte les Repositories et les arguments de navigation (SavedStateHandle). */
object FabriqueViewModels {
    val Factory = viewModelFactory {
        initializer { ProfilsViewModel(app(), app().profilRepository) }
        initializer {
            RandonneesViewModel(createSavedStateHandle(), app().randonneeRepository, app().profilRepository)
        }
        initializer {
            FormulaireViewModel(
                createSavedStateHandle(), app().randonneeRepository, app().sentierRepository, app().localisation
            )
        }
        initializer {
            DetailViewModel(createSavedStateHandle(), app().randonneeRepository, app().profilRepository)
        }
    }

    private fun CreationExtras.app(): SentiersApp = this[APPLICATION_KEY] as SentiersApp
}
