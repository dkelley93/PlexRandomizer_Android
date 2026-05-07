# Plex Randomizer

An Android app that connects to your Plex server to randomly select media items based on genre preferences.

## Features

- **Random Selection**: Choose 1-10 random items from your Plex library
- **Genre Filtering**: Filter by specific genres or select "Any" for the entire library
- **Dynamic Genre List**: Automatically fetches available genres from your Plex server
- **Fallback Support**: Includes default genre list if server is unavailable
- **Modern UI**: Built with Jetpack Compose and Material3 design


## Requirements

- Android 8.0 (API level 26) or higher
- A Plex server with API access
- Plex API key

## Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/PlexRandomizer.git
cd PlexRandomizer
```

2. Configure your Plex API credentials:
```bash
cp local.properties.example local.properties
```

3. Edit `local.properties` and add your Plex server details:
```properties
plex.api.host=http://your-plex-server:5140
plex.api.key=your-api-key-here
```

4. Build the project:
```bash
./gradlew assembleDebug
```

5. Install on your device or emulator:
```bash
./gradlew installDebug
```


## Usage

1. Select the number of items to randomize (1-10)
2. Choose a genre filter (or "Any" for no filter)
3. Tap "Randomize" to fetch and display results
4. Results will appear in a scrollable list below the buttons

## Tech Stack

- **Language**: Kotlin 2.0.21
- **UI Framework**: Jetpack Compose
- **Design System**: Material3
- **Networking**: HttpURLConnection
- **Build System**: Gradle with Kotlin DSL
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 36 (Android 14)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/kelley/plexrandomizer/
│   │   └── MainActivity.kt          # Main activity and UI logic
│   ├── res/                         # Resources (layouts, strings, etc.)
│   └── AndroidManifest.xml          # App manifest
├── build.gradle.kts                 # App-level build configuration
local.properties.example             # Configuration template
```

## Security

- Sensitive configuration (API key, server host) is stored in `local.properties`
- This file is included in `.gitignore` and will not be committed to version control
- BuildConfig fields are used to access these values at runtime

## License

*(Add your license here)*

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## Troubleshooting

**App shows "Error" message**
- Verify your Plex server is running and accessible
- Check that the host URL in `local.properties` is correct
- Ensure your API key is valid
- Make sure your device can reach the Plex server (network connectivity)

**Genres not loading**
- The app will fall back to a default genre list if the server is unavailable
- Check your server URL and API key configuration
