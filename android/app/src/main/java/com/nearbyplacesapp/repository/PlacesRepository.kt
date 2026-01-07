package com.nearbyplacesapp.repository

import com.nearbyplacesapp.models.Place
import com.nearbyplacesapp.models.UserLocation
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class PlacesRepository {

    suspend fun getNearbyPlaces(userLocation: UserLocation): List<Place> {
        // Mock data - Replace with actual API call
        val mockPlaces = listOf(
            Place("1", "Central Park", userLocation.latitude + 0.01, userLocation.longitude + 0.01, 0.0),
            Place("2", "Coffee Shop", userLocation.latitude - 0.02, userLocation.longitude + 0.015, 0.0),
            Place("3", "Restaurant", userLocation.latitude + 0.015, userLocation.longitude - 0.01, 0.0),
            Place("4", "Library", userLocation.latitude - 0.01, userLocation.longitude - 0.02, 0.0),
            Place("5", "Gym", userLocation.latitude + 0.02, userLocation.longitude + 0.02, 0.0),
            Place("6", "Shopping Mall", userLocation.latitude - 0.015, userLocation.longitude + 0.01, 0.0),
            Place("7", "Hospital", userLocation.latitude + 0.025, userLocation.longitude - 0.015, 0.0),
            Place("8", "School", userLocation.latitude - 0.005, userLocation.longitude + 0.025, 0.0)
        )

        return mockPlaces.map { place ->
            place.copy(distance = calculateDistance(
                userLocation.latitude,
                userLocation.longitude,
                place.latitude,
                place.longitude
            ))
        }.sortedBy { it.distance }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // kilometers

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }
}
