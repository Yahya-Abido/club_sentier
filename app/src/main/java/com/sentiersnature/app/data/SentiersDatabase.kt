package com.sentiersnature.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Profil::class, Sentier::class, Randonnee::class],
    version = 1,
    exportSchema = true
)
abstract class SentiersDatabase : RoomDatabase() {
    abstract fun profilDao(): ProfilDao
    abstract fun sentierDao(): SentierDao
    abstract fun randonneeDao(): RandonneeDao

    companion object {
        @Volatile
        private var instance: SentiersDatabase? = null

        /** Singleton : une seule connexion à la base pour toute l'application. */
        fun obtenir(context: Context): SentiersDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SentiersDatabase::class.java,
                    "sentiers_nature.db"
                )
                    .addCallback(PrechargementCallback)
                    .build()
                    .also { instance = it }
            }

        /** Catalogue de sentiers préchargé (cahier des charges, section 6.2). */
        val SENTIERS_INITIAUX = listOf(
            Sentier(nom = "Sentier du Calvaire", parc = "Parc national d'Oka", region = "Laurentides", distanceKm = 5.5, difficulte = Difficulte.FACILE),
            Sentier(nom = "Sentier Pain de Sucre", parc = "Mont Saint-Hilaire", region = "Montérégie", distanceKm = 4.0, difficulte = Difficulte.INTERMEDIAIRE),
            Sentier(nom = "Chemin Olmsted", parc = "Parc du Mont-Royal", region = "Montréal", distanceKm = 5.6, difficulte = Difficulte.FACILE),
            Sentier(nom = "Sentier La Roche", parc = "Parc national du Mont-Tremblant", region = "Laurentides", distanceKm = 6.0, difficulte = Difficulte.DIFFICILE),
            Sentier(nom = "Sentier des Escarpements", parc = "Parc national de la Yamaska", region = "Cantons-de-l'Est", distanceKm = 3.5, difficulte = Difficulte.INTERMEDIAIRE)
        )

        /** Insère le catalogue à la création de la base (requêtes paramétrées). */
        private object PrechargementCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                SENTIERS_INITIAUX.forEach { s ->
                    db.execSQL(
                        "INSERT INTO sentier (nom, parc, region, distanceKm, difficulte) VALUES (?, ?, ?, ?, ?)",
                        arrayOf(s.nom, s.parc, s.region, s.distanceKm, s.difficulte.name)
                    )
                }
            }
        }
    }
}
