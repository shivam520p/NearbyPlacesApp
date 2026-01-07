package com.nearbyplacesapp.modules

import android.content.Intent
import android.provider.Settings
import com.facebook.react.bridge.*
import com.nearbyplacesapp.models.UserLocation
import com.nearbyplacesapp.repository.LocationRepository
import com.nearbyplacesapp.repository.PlacesRepository
import kotlinx.coroutines.*

class LocationModule(
    reactContext: ReactApplicationContext
) : ReactContextBaseJavaModule(reactContext), CoroutineScope {

    private val job = SupervisorJob()
    override val coroutineContext = Dispatchers.Main + job

    private val locationRepository = LocationRepository(reactContext)
    private val placesRepository = PlacesRepository()

    override fun getName(): String = "LocationModule"

    @ReactMethod
    fun getCurrentLocation(promise: Promise) {
        launch {
            try {
                val location = locationRepository.getCurrentLocation()
                val map = Arguments.createMap().apply {
                    putDouble("latitude", location.latitude)
                    putDouble("longitude", location.longitude)
                }
                promise.resolve(map)
            } catch (e: Exception) {
                promise.reject("LOCATION_ERROR", e.message)
            }
        }
    }

    @ReactMethod
    fun getNearbyPlaces(latitude: Double, longitude: Double, promise: Promise) {
        launch {
            try {
                val places = placesRepository.getNearbyPlaces(
                    UserLocation(latitude, longitude)
                )

                val array = Arguments.createArray()
                places.forEach { place ->
                    val map = Arguments.createMap().apply {
                        putString("id", place.id)
                        putString("name", place.name)
                        putDouble("latitude", place.latitude)
                        putDouble("longitude", place.longitude)
                        putDouble("distance", place.distance)
                    }
                    array.pushMap(map)
                }
                promise.resolve(array)
            } catch (e: Exception) {
                promise.reject("PLACES_ERROR", e.message)
            }
        }
    }

    @ReactMethod
    fun openLocationSettings() {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        reactApplicationContext.startActivity(intent)
    }

    override fun invalidate() {
        super.invalidate()
        job.cancel()
    }
}
