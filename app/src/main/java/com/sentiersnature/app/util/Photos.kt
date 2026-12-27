package com.sentiersnature.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

/** Gestion de la photo de profil : copie locale pour qu'elle persiste. */
object Photos {
    /** Copie l'image choisie dans le stockage privé de l'app et retourne son chemin. */
    fun copierPhotoProfil(context: Context, uri: Uri): String? = try {
        val dossier = File(context.filesDir, "photos").apply { mkdirs() }
        val fichier = File(dossier, "profil_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { entree ->
            fichier.outputStream().use { sortie -> entree.copyTo(sortie) }
        }
        if (fichier.length() > 0) fichier.absolutePath else null
    } catch (e: Exception) {
        null
    }

    /** Charge une miniature (réduite) pour éviter de saturer la mémoire. */
    fun chargerMiniature(chemin: String, taille: Int = 256): Bitmap? = try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(chemin, options)
        var echelle = 1
        while (options.outWidth / echelle > taille * 2 || options.outHeight / echelle > taille * 2) echelle *= 2
        BitmapFactory.decodeFile(chemin, BitmapFactory.Options().apply { inSampleSize = echelle })
    } catch (e: Exception) {
        null
    }

    fun supprimer(chemin: String?) {
        if (chemin != null) runCatching { File(chemin).delete() }
    }
}
