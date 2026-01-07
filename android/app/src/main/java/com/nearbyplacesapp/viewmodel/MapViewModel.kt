package com.nearbyplacesapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nearbyplacesapp.models.Place
import com.nearbyplacesapp.models.UserLocation
import com.nearbyplacesapp.repository.LocationRepository
import com.nearbyplacesapp.repository.PlacesRepository
import kotlinx.coroutines.launch

class MapViewModel(context: Context) : ViewModel() {

    private val locationRepository = LocationRepository(context)
    private val placesRepository = PlacesRepository()

    fun getCurrentLocation(
        onSuccess: (UserLocation) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val location = locationRepository.getCurrentLocation()
                onSuccess(location)
            } catch (e: Exception) {
                onError(e.message ?: "Failed to get location")
            }
        }
    }

    fun getNearbyPlaces(
        userLocation: UserLocation,
        onSuccess: (List<Place>) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val places = placesRepository.getNearbyPlaces(userLocation)
                onSuccess(places)
            } catch (e: Exception) {
                onError(e.message ?: "Failed to fetch nearby places")
            }
        }
    }
}
