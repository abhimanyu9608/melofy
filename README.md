# 🎵 Melofy — Music Streaming App

**Melofy** is a modern Android music streaming app powered by the [Audius](https://audius.co/) decentralized music platform. Discover trending tracks, explore genres, follow artists, and enjoy a rich Now Playing experience — all for free.

---

## ✨ Features

### 🏠 Home
- **Trending tracks** with time filters — This Week / Month / Year
- **Featured banner** with top track artwork
- **Trending Playlists** — curated playlists with cover art
- **🎵 New Albums** — horizontal album row with "ALBUM" badge, artist name, and track count
- **Featured Artists** — popular artist cards with avatars and verified badges
- **Genre Categories** — image-poster cards (Bollywood, Hollywood, Pop, Hip-Hop, EDM, R&B, Hindi, and more)
- **More Languages** — Bhojpuri, Gujarati, Marathi, Punjabi, Tamil pills with cover images
- **🇮🇳 Hindi Trending** — dedicated Hindi music section
- **🔥 Underground** — hidden gems from Audius underground trending
- **🎸 Pop Hits / 🎤 Hip-Hop / ⚡ Electronic** — genre-specific monthly trending rows

### 🔍 Search
- **Track search** and **Artist search** with mode switcher
- **Genre browse cards** when search is empty (Bollywood, Pop, EDM, Hip-Hop...)
- **Popular searches** quick-tap suggestions
- **Artist results** with avatar, verified badge, and follower count

### 🎵 Now Playing
- **Spinning vinyl** artwork that pauses when music pauses
- **Interactive waveform** — tap or drag to seek anywhere
- **Loop / Shuffle** controls
- **Playback speed** picker (0.5× to 2×)
- **Sleep timer** (15 / 30 / 45 / 60 min) with live countdown
- **Add to Favourites** synced to Profile
- **Queue view** — full playback queue sheet, tap to jump
- **Track Comments** — real Audius comments per song
- **Car Mode** — full-screen large controls for driving
- **3-dot menu** — Share, Add to Playlist, Car Mode shortcuts
- **Artist tap** — tap artist name to open their full profile

### 🎤 Artist Profile
- Cover photo header with gradient overlay
- Circular avatar, verified badge, follower and track count
- Artist bio
- Full track list

### 👤 Profile
- Favourites count and song list (persisted with SharedPreferences)
- Recently Played history (up to 50 tracks)

### 📚 Library
- Browse all trending playlists
- **Albums section** — filter and display albums separately with artwork badges

### 🔔 Background Playback
- Persistent media notification with album art and playback controls
- Lock screen controls
- **Mini player restores** after app is reopened from lock screen or process kill
- 500 MB on-device audio cache (Media3 `SimpleCache`) — plays cached songs offline
- Powered by Media3 / ExoPlayer `MediaSessionService`

### 💫 Splash Screen
- Animated audio waveform logo with spring-bounce animation
- Pulse ring glow effect
- Smooth "MELOFY" brand reveal

---

## 📸 Screenshots

| Home | Now Playing | Search |
|------|-------------|--------|
| <img src="screenshots/home.png" width="220"/> | <img src="screenshots/now_playing.png" width="220"/> | <img src="screenshots/search.png" width="220"/> |

| Library | Profile | Genre Rows |
|---------|---------|------------|
| <img src="screenshots/library.png" width="220"/> | <img src="screenshots/profile.png" width="220"/> | <img src="screenshots/home_genres.png" width="220"/> |

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + StateFlow |
| Audio | Media3 / ExoPlayer + MediaSessionService |
| Networking | Retrofit 2 + OkHttp + Gson |
| Images | Coil (AsyncImage) |
| Storage | SharedPreferences (Favourites, Recently Played) |
| API | [Audius Decentralized Music API](https://audiusproject.github.io/api-docs/) |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+
- JDK 17 (bundled with Android Studio)

### Build & Run

```bash
# Clone the repo
git clone https://github.com/abhimanyu9608/melofy.git
cd melofy

# Build via command line
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

APK output path:
```
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📁 Project Structure

```
app/src/main/java/com/crimson/music/
├─ MainActivity.kt
├─ data/
│  ├─ Models.kt               # Track, Artist, Playlist, Comment data classes
│  ├─ AudiusApi.kt            # Retrofit interface
│  ├─ AudiusRepository.kt     # API calls + discovery node resolution
│  ├─ FavouritesRepository.kt # SharedPreferences favourites
│  └─ RecentlyPlayedRepository.kt
├─ player/
│  ├─ PlaybackService.kt      # MediaSessionService (background playback)
│  └─ PlayerViewModel.kt      # ExoPlayer + MediaController state
└─ ui/
   ├─ theme/                  # Colors, Typography
   ├─ components/             # CoverArt, TrackRow, Equalizer
   ├─ screens/
   │  ├─ SplashScreen.kt
   │  ├─ HomeScreen.kt
   │  ├─ SearchScreen.kt
   │  ├─ NowPlayingScreen.kt
   │  ├─ ArtistScreen.kt
   │  ├─ QueueSheet.kt
   │  ├─ CommentsSheet.kt
   │  ├─ CarModeScreen.kt
   │  ├─ CategoryScreen.kt
   │  ├─ ProfileScreen.kt
   │  ├─ PlaylistScreen.kt
   │  └─ LibraryScreen.kt
   ├─ ContentViewModel.kt
   └─ CrimsonApp.kt           # Root scaffold, navigation, mini-player
```

---

## 📝 Notes

- Music catalog is from Audius' independent-artist library (mainstream label music requires paid licensing)
- All playback streams standard quality from Audius nodes
- No login or offline downloads (Audius public API is anonymous)

---

> Built with Kotlin + Jetpack Compose · Powered by [Audius](https://audius.co/)
