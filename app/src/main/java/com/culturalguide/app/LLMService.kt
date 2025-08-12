package com.culturalguide.app

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

class LLMService {
    
    private val client = OkHttpClient()
    private val gson = Gson()
    
    // You can switch between different LLM providers by changing these constants
    companion object {
        private const val OPENAI_API_URL = "https://api.openai.com/v1/chat/completions"
        private const val TAG = "LLMService"
        
        // Add your API key here - in production, store this securely
        private const val apiKey = "your-openai-api-key-here"
    }
    
    fun generateStory(prompt: String, callback: (String) -> Unit) {
        val request = createOpenAIRequest(prompt)
        
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "API call failed", e)
                callback("Sorry, I couldn't connect to generate a story about this location. Please check your internet connection.")
            }
            
            override fun onResponse(call: Call, response: Response) {
                response.body?.let { responseBody ->
                    try {
                        val responseText = responseBody.string()
                        val openAIResponse = gson.fromJson(responseText, OpenAIResponse::class.java)
                        
                        val story = openAIResponse.choices?.firstOrNull()?.message?.content
                            ?: "I couldn't generate a story for this location right now."
                            
                        callback(story)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing response", e)
                        callback("I encountered an error while generating the story. Let me try again later.")
                    }
                } ?: callback("No response received from the service.")
            }
        })
    }
    
    private fun createOpenAIRequest(prompt: String): Request {
        val requestBody = OpenAIRequest(
            model = "gpt-3.5-turbo",
            messages = listOf(
                Message(
                    role = "system",
                    content = """You are a knowledgeable local cultural guide with expertise in history, 
                        architecture, culture, and interesting local stories. You speak in a friendly, 
                        engaging manner as if you're walking alongside someone exploring the city. 
                        Keep responses conversational and informative, around 2-3 sentences."""
                ),
                Message(
                    role = "user", 
                    content = prompt
                )
            ),
            maxTokens = 150,
            temperature = 0.7
        )
        
        val json = gson.toJson(requestBody)
        val body = json.toRequestBody("application/json".toMediaType())
        
        return Request.Builder()
            .url(OPENAI_API_URL)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()
    }
    
    // Alternative method for Claude API (Anthropic)
    fun generateStoryWithClaude(prompt: String, callback: (String) -> Unit) {
        // Implementation for Claude API would go here
        // This would require different request format and endpoint
        callback("Claude integration would be implemented here with different API structure.")
    }
    
    // Fallback method with mock responses for testing without API key
    fun generateMockStory(prompt: String, callback: (String) -> Unit) {
        val mockStories = listOf(
            "This area has a fascinating history! Many of the buildings here date back to the early 1900s, when this was the heart of the city's commercial district.",
            "You're standing in what was once a bustling marketplace. Local merchants would gather here every morning to sell fresh produce and handmade goods.",
            "This location is known for its unique architecture - notice how the building styles reflect the cultural influences of different immigrant communities who settled here.",
            "Legend has it that a famous writer used to frequent the café that once stood here, often spending entire afternoons working on their manuscripts.",
            "This spot offers a perfect view of the old town hall. The clock tower you see was built in 1895 and still keeps perfect time today!"
        )
        
        // Simulate network delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            callback(mockStories.random())
        }, 1000)
    }
    
    // Data classes for OpenAI API
    data class OpenAIRequest(
        val model: String,
        val messages: List<Message>,
        @SerializedName("max_tokens") val maxTokens: Int,
        val temperature: Double
    )
    
    data class Message(
        val role: String,
        val content: String
    )
    
    data class OpenAIResponse(
        val choices: List<Choice>?
    )
    
    data class Choice(
        val message: Message?
    )
}