# Cultural Guide Android App

A location-aware Android application that acts as your personal cultural guide, using GPS and AI to provide engaging conversations about places as you explore the city.

## Features

- **GPS Location Tracking**: Automatically detects your location and triggers stories about nearby places
- **AI-Powered Conversations**: Uses LLM APIs (OpenAI/Claude) to generate contextual, engaging stories about locations
- **Chat Interface**: Natural conversation UI that feels like talking to a knowledgeable local guide
- **Caching System**: Stores previously generated stories for offline access and efficient API usage
- **Permission Handling**: Properly requests and handles location permissions
- **Material Design**: Clean, modern Android UI following Material Design principles

## Setup Instructions

### Prerequisites

1. Android Studio (latest version)
2. Android SDK (API level 24 or higher)
3. LLM API key (OpenAI or Claude)

### Installation

1. Clone or copy the project files to your Android Studio workspace
2. Open the project in Android Studio
3. Add your API key to `LLMService.kt`:
   ```kotlin
   private const val apikey = "your-api-key-here"
   ```
4. Build and run the application on a device with GPS capabilities

### Project Structure

```
CulturalGuideApp/
├── src/main/
│   ├── java/com/culturalguide/app/
│   │   ├── MainActivity.kt          # Main activity with location tracking
│   │   ├── ChatAdapter.kt           # RecyclerView adapter for chat messages
│   │   ├── ChatMessage.kt           # Data class for chat messages
│   │   ├── LLMService.kt            # Service for AI API integration
│   │   ├── LocationService.kt       # Location and POI management
│   │   └── CacheManager.kt          # Caching system for stories
│   └── res/
│       ├── layout/                  # XML layout files
│       ├── values/                  # Colors, strings, themes
│       └── drawable/                # Message background drawables
├── AndroidManifest.xml              # App permissions and configuration
└── build.gradle                     # Dependencies and build config
```

## How It Works

1. **Location Detection**: The app continuously tracks your GPS location
2. **Story Generation**: When you move to a new area (>100m), it automatically generates a story about that location
3. **Conversation**: You can also ask questions about your current location or any topic
4. **Caching**: Stories are cached locally to reduce API calls and enable offline access
5. **UI Updates**: All interactions happen through a clean chat interface

## API Integration

The app supports multiple LLM providers:

- **OpenAI GPT-3.5/4**: Default integration with conversational prompts
- **Claude (Anthropic)**: Alternative implementation ready for Claude API
- **Mock Mode**: For testing without API keys

## Permissions

The app requires these permissions:
- `ACCESS_FINE_LOCATION`: For precise GPS tracking
- `ACCESS_COARSE_LOCATION`: Fallback location method
- `INTERNET`: For API calls to generate stories
- `ACCESS_NETWORK_STATE`: To check connectivity

## Customization

### Adding New LLM Providers

1. Extend `LLMService.kt` with new API integration methods
2. Update request/response data classes as needed
3. Modify the API calling logic in `MainActivity.kt`

### Modifying Location Triggers

- Change `shouldTriggerLocationStory()` logic in `MainActivity.kt`
- Adjust the distance threshold (currently 100 meters)
- Modify location update intervals in the constants

### UI Customization

- Colors: Edit `res/values/colors.xml`
- Themes: Modify `res/values/themes.xml`
- Message styling: Update drawable resources
- Layout: Adjust XML files in `res/layout/`

## Testing

For testing without actual movement:
1. Use Android Studio's location simulation
2. Enable mock location mode
3. Use the `generateMockStory()` method for offline testing

## Future Enhancements

- Offline POI database integration
- Voice interaction capabilities  
- Photo recognition for landmarks
- Multi-language support
- Social features (share discoveries)
- Route planning with cultural stops

## Dependencies

Key libraries used:
- Google Play Services (Location, Maps)
- Retrofit (HTTP client)
- Material Components
- Gson (JSON parsing)
- Glide (Image loading - for future features)

## License

This project is open source. Feel free to modify and adapt for your needs.