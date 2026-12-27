package com.sentiersnature.app.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Fonctions de formatage pures (testées dans les tests unitaires). */
object Formats {
    private val formatDate = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.CANADA_FRENCH)

    /** 105 -> "1 h 45", 45 -> "45 min", 120 -> "2 h". */
    fun duree(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "$m min"
            m == 0 -> "$h h"
            else -> "$h h ${m.toString().padStart(2, '0')}"
        }
    }

    /** "2026-10-12" -> "12 oct. 2026". */
    fun date(iso: String): String =
        try { LocalDate.parse(iso).format(formatDate) } catch (e: Exception) { iso }

    /** 5.5 -> "5,5 km". */
    fun distance(km: Double): String = String.format(Locale.CANADA_FRENCH, "%.1f km", km)

    fun coordonnees(lat: Double, lon: Double): String =
        String.format(Locale.CANADA_FRENCH, "%.5f, %.5f", lat, lon)
}
