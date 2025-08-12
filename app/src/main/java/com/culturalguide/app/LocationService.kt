package com.culturalguide.app

import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.util.Log

class LocationService : Service() {
    
    companion object {
        private const val TAG = "LocationService"
        private const val NOTIFICATION_ID = 1001
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "LocationService created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "LocationService destroyed")
    }
    
    // Method to check if location is near a point of interest
    fun isNearPointOfInterest(location: Location): Boolean {
        // This would contain logic to check against a database of POIs
        // For now, return true for demonstration
        return true
    }
    
    // Method to get nearby points of interest
    fun getNearbyPOIs(location: Location, radiusMeters: Double): List<PointOfInterest> {
        // In a real implementation, this would query a database or API
        // For now, return mock data
        return listOf(
            PointOfInterest(
                name = "Historic Town Square",
                description = "The heart of the old city",
                latitude = location.latitude + 0.001,
                longitude = location.longitude + 0.001,
                category = "Historical"
            ),
            PointOfInterest(
                name = "Local Art Gallery",
                description = "Contemporary art from local artists",
                latitude = location.latitude - 0.001,
                longitude = location.longitude - 0.001,
                category = "Culture"
            )
        )
    }
    
    data class PointOfInterest(
        val name: String,
        val description: String,
        val latitude: Double,
        val longitude: Double,
        val category: String
    )
}