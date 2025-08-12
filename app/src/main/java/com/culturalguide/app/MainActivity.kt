package com.culturalguide.app

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.culturalguide.app.databinding.ActivityMainBinding
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var llmService: LLMService
    private lateinit var locationService: LocationService
    
    private var currentLocation: Location? = null
    private val chatMessages = mutableListOf<ChatMessage>()
    
    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1000
        private const val LOCATION_UPDATE_INTERVAL = 10000L // 10 seconds
        private const val LOCATION_FASTEST_INTERVAL = 5000L // 5 seconds
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        initializeServices()
        setupUI()
        checkLocationPermissions()
    }
    
    private fun initializeServices() {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        llmService = LLMService()
        locationService = LocationService()
        
        // Setup location callback
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    onLocationUpdate(location)
                }
            }
        }
    }
    
    private fun setupUI() {
        // Setup RecyclerView for chat
        chatAdapter = ChatAdapter(chatMessages)
        binding.chatRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = chatAdapter
        }
        
        // Setup send button
        binding.sendButton.setOnClickListener {
            sendUserMessage()
        }
        
        // Welcome message
        addWelcomeMessage()
    }
    
    private fun addWelcomeMessage() {
        val welcomeMessage = ChatMessage(
            text = "Hello! I'm your cultural guide. I'll share interesting stories about places around you as you explore the city. Let me know when you're ready to start walking!",
            isUser = false,
            timestamp = System.currentTimeMillis()
        )
        chatMessages.add(welcomeMessage)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
    }
    
    private fun checkLocationPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            startLocationUpdates()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates()
            } else {
                Toast.makeText(this, "Location permission required for cultural guide", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.create().apply {
            interval = LOCATION_UPDATE_INTERVAL
            fastestInterval = LOCATION_FASTEST_INTERVAL
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }
        
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                mainLooper
            )
        }
    }
    
    private fun onLocationUpdate(location: Location) {
        val previousLocation = currentLocation
        currentLocation = location
        
        // Check if we've moved to a new interesting location
        if (shouldTriggerLocationStory(previousLocation, location)) {
            generateLocationStory(location)
        }
        
        // Update UI with current location
        updateLocationDisplay(location)
    }
    
    private fun shouldTriggerLocationStory(previous: Location?, current: Location): Boolean {
        // If no previous location, trigger story
        if (previous == null) return true
        
        // If moved more than 100 meters, trigger new story
        val distance = previous.distanceTo(current)
        return distance > 100f
    }
    
    private fun generateLocationStory(location: Location) {
        val prompt = createLocationPrompt(location)
        
        llmService.generateStory(prompt) { story ->
            runOnUiThread {
                addBotMessage(story)
            }
        }
    }
    
    private fun createLocationPrompt(location: Location): String {
        return """
        I'm at coordinates ${location.latitude}, ${location.longitude}. 
        Act as a knowledgeable local guide and tell me something interesting about this location.
        Include historical facts, cultural significance, or interesting stories.
        Keep it engaging and conversational, as if you're walking with me.
        Respond in 2-3 sentences maximum.
        """.trimIndent()
    }
    
    private fun sendUserMessage() {
        val message = binding.messageInput.text?.toString()?.trim() ?: ""
        if (message.isNotEmpty()) {
            addUserMessage(message)
            binding.messageInput.text?.clear()
            
            // Generate contextual response
            val contextualPrompt = createContextualPrompt(message)
            llmService.generateStory(contextualPrompt) { response ->
                runOnUiThread {
                    addBotMessage(response)
                }
            }
        }
    }
    
    private fun createContextualPrompt(userMessage: String): String {
        val locationContext = currentLocation?.let { 
            "I'm currently at ${it.latitude}, ${it.longitude}. " 
        } ?: ""
        
        return """
        ${locationContext}The user asked: "$userMessage"
        
        Respond as a knowledgeable local cultural guide. Be helpful, informative, and engaging.
        If the question is location-related, provide specific local information.
        Keep responses concise and conversational.
        """.trimIndent()
    }
    
    private fun addUserMessage(text: String) {
        val message = ChatMessage(
            text = text,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        chatMessages.add(message)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        scrollToBottom()
    }
    
    private fun addBotMessage(text: String) {
        val message = ChatMessage(
            text = text,
            isUser = false,
            timestamp = System.currentTimeMillis()
        )
        chatMessages.add(message)
        chatAdapter.notifyItemInserted(chatMessages.size - 1)
        scrollToBottom()
    }
    
    private fun updateLocationDisplay(location: Location) {
        binding.locationDisplay.text = "📍 ${location.latitude}, ${location.longitude}"
    }
    
    private fun scrollToBottom() {
        if (chatMessages.isNotEmpty()) {
            binding.chatRecyclerView.scrollToPosition(chatMessages.size - 1)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }
}