package com.sentiersnature.app

import android.app.Application
import com.sentiersnature.app.data.ProfilRepository
import com.sentiersnature.app.data.RandonneeRepository
import com.sentiersnature.app.data.SentierRepository
import com.sentiersnature.app.data.SentiersDatabase
import com.sentiersnature.app.util.Localisation

/** Conteneur simple des dépendances, partagé par les ViewModels. */
class SentiersApp : Application() {
    private val base by lazy { SentiersDatabase.obtenir(this) }
    val profilRepository by lazy { ProfilRepository(base.profilDao()) }
    val sentierRepository by lazy { SentierRepository(base.sentierDao()) }
    val randonneeRepository by lazy { RandonneeRepository(base.randonneeDao()) }
    val localisation by lazy { Localisation(this) }
}
