package com.culturalguide.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CacheManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("cultural_guide_cache", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val KEY_CACHED_STORIES = "cached_stories"
        private const val KEY_VISITED_LOCATIONS = "visited_locations"
        private const val CACHE_EXPIRY_HOURS = 24
    }
    
    // Cache story for a location
    fun cacheStory(latitude: Double, longitude: Double, story: String) {
        val cacheKey = createLocationKey(latitude, longitude)
        val cachedStory = CachedStory(
            story = story,
            timestamp = System.currentTimeMillis(),
            latitude = latitude,
            longitude = longitude
        )
        
        val cachedStories = getCachedStories().toMutableMap()
        cachedStories[cacheKey] = cachedStory
        
        sharedPreferences.edit()
            .putString(KEY_CACHED_STORIES, gson.toJson(cachedStories))
            .apply()
    }
    
    // Get cached story for a location
    fun getCachedStory(latitude: Double, longitude: Double, radiusMeters: Double = 50.0): String? {
        val cachedStories = getCachedStories()
        
        for ((key, cachedStory) in cachedStories) {
            if (isLocationWithinRadius(latitude, longitude, cachedStory.latitude, cachedStory.longitude, radiusMeters)) {
                // Check if cache is still valid
                if (isCacheValid(cachedStory.timestamp)) {
                    return cachedStory.story
                }
            }
        }
        return null
    }
    
    // Mark location as visited
    fun markLocationAsVisited(latitude: Double, longitude: Double) {
        val visitedLocations = getVisitedLocations().toMutableSet()
        val locationKey = createLocationKey(latitude, longitude)
        visitedLocations.add(locationKey)
        
        sharedPreferences.edit()
            .putStringSet(KEY_VISITED_LOCATIONS, visitedLocations)
            .apply()
    }
    
    // Check if location has been visited
    fun hasVisitedLocation(latitude: Double, longitude: Double, radiusMeters: Double = 100.0): Boolean {
        val visitedLocations = getVisitedLocations()
        val visitedLocationsList = getCachedStories()
        
        for ((key, cachedStory) in visitedLocationsList) {
            if (visitedLocations.contains(key) && 
                isLocationWithinRadius(latitude, longitude, cachedStory.latitude, cachedStory.longitude, radiusMeters)) {
                return true
            }
        }
        return false
    }
    
    // Clear expired cache entries
    fun clearExpiredCache() {
        val cachedStories = getCachedStories().filter { (_, story) ->
            isCacheValid(story.timestamp)
        }
        
        sharedPreferences.edit()
            .putString(KEY_CACHED_STORIES, gson.toJson(cachedStories))
            .apply()
    }
    
    // Clear all cache
    fun clearAllCache() {
        sharedPreferences.edit()
            .remove(KEY_CACHED_STORIES)
            .remove(KEY_VISITED_LOCATIONS)
            .apply()
    }
    
    private fun getCachedStories(): Map<String, CachedStory> {
        val json = sharedPreferences.getString(KEY_CACHED_STORIES, null) ?: return emptyMap()
        val type = object : TypeToken<Map<String, CachedStory>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    private fun getVisitedLocations(): Set<String> {
        return sharedPreferences.getStringSet(KEY_VISITED_LOCATIONS, emptySet()) ?: emptySet()
    }
    
    private fun createLocationKey(latitude: Double, longitude: Double): String {
        // Round to 4 decimal places for reasonable precision (~11m)
        val roundedLat = Math.round(latitude * 10000.0) / 10000.0
        val roundedLng = Math.round(longitude * 10000.0) / 10000.0
        return "${roundedLat},${roundedLng}"
    }
    
    private fun isLocationWithinRadius(
        lat1: Double, lng1: Double, 
        lat2: Double, lng2: Double, 
        radiusMeters: Double
    ): Boolean {
        val distance = calculateDistance(lat1, lng1, lat2, lng2)
        return distance <= radiusMeters
    }
    
    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371000.0 // Earth's radius in meters
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return earthRadius * c
    }
    
    private fun isCacheValid(timestamp: Long): Boolean {
        val currentTime = System.currentTimeMillis()
        val hoursSinceCache = (currentTime - timestamp) / (1000 * 60 * 60)
        return hoursSinceCache < CACHE_EXPIRY_HOURS
    }
    
    data class CachedStory(
        val story: String,
        val timestamp: Long,
        val latitude: Double,
        val longitude: Double
    )
}