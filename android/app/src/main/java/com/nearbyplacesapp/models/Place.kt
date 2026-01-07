package com.nearbyplacesapp.models

data class Place(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val distance: Double
)

data class UserLocation(
    val latitude: Double,
    val longitude: Double
)
