# Nearby Places Map App

A React Native app with Android Native MVVM architecture for displaying nearby places on a map.

## Architecture

### MVVM Structure (Android Native)

#### Model Layer
- **Place.kt**: Data model for place information
- **UserLocation.kt**: Data model for user location

#### Repository Layer
- **LocationRepository.kt**: Handles location fetching using Android Location APIs
  - Uses FusedLocationProviderClient for accurate location
  - Implements async operations with Kotlin Coroutines
  - Handles permission checks

- **PlacesRepository.kt**: Manages nearby places data
  - Fetches nearby places (currently using mock data)
  - Calculates distance between user and places
  - Can be extended to use real API (Google Places, etc.)

#### ViewModel Layer
- **MapViewModel.kt**: Business logic and state management
  - Coordinates between repositories
  - Exposes async methods to Native Module
  - Handles error states

#### Bridge Layer
- **LocationModule.kt**: Native Module bridge between Android and React Native
  - Exposes location and places data to React Native
  - Uses Promise-based async API
  - Converts Kotlin data to React Native readable format

### React Native UI Layer
- **App.tsx**: Pure UI implementation
  - Displays map using react-native-maps
  - Shows markers for nearby places
  - Handles marker interactions
  - No business logic - all data comes from Native Module

## Setup Instructions

1. Initialize project:
## 🚀 Getting Started
Ensure you have:
- Node.js ≥ 18
- Yarn or npm
- Android Studio
- Android SDK (API 24+)
- Java 17
- Android Emulator or Physical Device (with Google Play Services)

---

2. Initialize Project:
```bash
npx @react-native-community/cli init NearbyPlacesApp
cd NearbyPlacesApp