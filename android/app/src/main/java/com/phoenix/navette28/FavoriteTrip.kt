package com.phoenix.navette28

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Mémorisation volontaire d'un seul trajet sur l'appareil.
 * Aucune donnée d'identité, date, horaire ou consentement n'est enregistrée.
 */
internal object FavoriteTrip {
    private val keys = listOf(
        "departureCommune", "departureDetail", "departure",
        "arrivalCommune", "arrivalDetail", "arrival"
    )

    fun load(prefs: SharedPreferences): Map<String, String>? {
        if (!prefs.getBoolean("saved", false)) return null
        val route = keys.associateWith { prefs.getString(it, "").orEmpty() }
        return route.takeIf(::validRoute)
    }

    fun save(prefs: SharedPreferences, values: Map<String, String>) {
        require(validRoute(values)) { "Choisissez deux lieux différents avant de mémoriser le trajet." }
        prefs.edit {
            clear()
            keys.forEach { putString(it, values[it].orEmpty()) }
            putBoolean("saved", true)
        }
    }

    fun clear(prefs: SharedPreferences) = prefs.edit { clear() }

    private fun validRoute(values: Map<String, String>): Boolean {
        val departure = values["departure"].orEmpty().trim()
        val arrival = values["arrival"].orEmpty().trim()
        return departure.length in 3..250 && arrival.length in 3..250 &&
            !departure.equals(arrival, ignoreCase = true) &&
            listOf("departure", "arrival").all { key ->
                val commune = values["${key}Commune"].orEmpty()
                commune.isNotBlank() && (commune != PricingCalculator.AUTRE_COMMUNE ||
                    !values["${key}Detail"].isNullOrBlank())
            }
    }
}
