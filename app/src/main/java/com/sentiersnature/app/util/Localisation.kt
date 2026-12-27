package com.sentiersnature.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** Résultat possible d'une demande de position. */
sealed class ResultatPosition {
    data class Succes(val latitude: Double, val longitude: Double) : ResultatPosition()
    data object PermissionRefusee : ResultatPosition()
    data object GpsDesactive : ResultatPosition()
    data class Erreur(val message: String) : ResultatPosition()
}

/** Obtient la position actuelle sans jamais faire planter l'application. */
class Localisation(private val context: Context) {

    fun permissionAccordee(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun gpsActive(): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return LocationManagerCompat.isLocationEnabled(lm)
    }

    @SuppressLint("MissingPermission") // la permission est vérifiée juste avant
    suspend fun positionActuelle(): ResultatPosition {
        if (!permissionAccordee()) return ResultatPosition.PermissionRefusee
        if (!gpsActive()) return ResultatPosition.GpsDesactive
        return try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val jeton = CancellationTokenSource()
            val position = withTimeoutOrNull(15_000) {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, jeton.token).await()
            } ?: client.lastLocation.await()
            jeton.cancel()
            if (position != null) ResultatPosition.Succes(position.latitude, position.longitude)
            else ResultatPosition.Erreur("Position introuvable. Réessayez à l'extérieur.")
        } catch (e: SecurityException) {
            ResultatPosition.PermissionRefusee
        } catch (e: Exception) {
            ResultatPosition.Erreur("Impossible d'obtenir la position.")
        }
    }
}
