# RessoClone

A full-featured Resso-inspired music streaming app built with **Jetpack Compose, Kotlin, Hilt, ExoPlayer, Room, Retrofit, WorkManager, Firebase, Google Play Billing, and Chromecast**.

---

## 🎯 Features Implemented

### 1. Core Music Playback
- Stream music tracks online (ExoPlayer)
- Play / Pause, Next / Previous
- Seek / position scrubbing
- Now-playing screen with album art, track title, artist
- **Background playback** via Foreground Service (mediaPlayback type)
- Headset / Bluetooth media button handling
- Auto-pause when headphones unplugged (AUDIO_BECOMING_NOISY)
- Wake lock to keep CPU alive during playback
- Ongoing playback notification with play/pause/next/prev actions

### 2. Audio Effects
- Equalizer-style presets: Normal, Baile Funk, Bass, Electronic, Forro, Hip Hop, Pop, Rock, Sertanejo, Vocal
- Equalizer icon button in player

### 3. Lyrics (Genius API)
- Lyrics button in player screen
- Genius API integration for searching song lyrics
- `LyricsService` + `LyricsRepository` + `GetLyrics` use case
- Synced lyrics support (`SyncedLine` model with timestamps)

### 4. Downloads & Offline Listening
- Download tracks for offline playback (Room database + WorkManager)
- Download tracking: `isDownloaded` flag, `downloadedAt` timestamp
- Download screen showing all downloaded tracks
- Download button per track
- `DownloadTrackWorker` for background downloads

### 5. Home / For You
- Featured tracks section
- Charts section
- New Releases section
- Horizontal track lists with album art
- Bottom navigation bar (6 tabs)

### 6. Search
- Search bar with real-time filtering
- Search tracks by title or artist
- "No results" empty state

### 7. Library / Playlists
- User profile header ("Hi, [Name]")
- Playlists list
- Create playlist dialog
- Playlist row with track count
- Downloads screen (separate tab content)

### 8. VIP / Premium + Google Play Billing
- Premium subscription upsell screen
- Features: Ad-free, Offline downloads, High-quality audio, Unlimited skips, Play on demand
- **Google Play Billing Library 6.2.1** integration
- `BillingRepository` + `BillingViewModel` for subscription management
- Query available subscriptions (monthly/yearly)
- Launch purchase flow via Google Play
- Premium status detection (`isPremium()`)
- Purchase success screen

### 9. Firebase Authentication
- **Firebase Auth** integration (FirebaseAuth)
- Anonymous sign-in
- Google Sign-In (ID token)
- Facebook Login (access token)
- Sign out
- Auth state listener (`AuthState`)
- `AuthViewModel` for sign-in flows
- Auth screen with guest/Google/Facebook options

### 10. Firebase Cloud Messaging (FCM)
- `FirebaseMessagingService` for push notifications
- `FirebaseInstanceIdService` for token refresh
- FCM integration ready for remote config and notifications

### 11. Chromecast Integration
- `ChromecastManager` using Cast Framework
- Cast device discovery and connection
- Cast tracks to Chromecast-enabled devices
- Cast button in player screen
- `RemoteMediaClient` for media control on cast device

### 12. Podcasts
- Podcasts screen with show list
- Podcast rows with cover art, title, publisher, episode count
- "Continue Listening" section placeholder

### 13. Snippets (Short-form Video)
- Snippets screen with vertical video cards
- Play button overlay on each snippet
- Placeholder for TikTok-like short music videos

### 14. Social Features
- **Social screen**: People to Follow with Follow/Following buttons
- **Comments screen**: Per-track comments with like button
- Comment input with post action
- User profile with follower/following counts

### 15. Settings
- Profile, Storage, Lock Screen, Explicit Content, Privacy, About
- Age verification, Region, Language
- Sync Contacts, Blocked Users

### 16. Networking & DI
- **Retrofit + Gson** API client with OkHttp logging
- **Hilt** dependency injection throughout
- Repository pattern with UseCases (clean architecture)
- Network security config (cleartext for localhost/dev)

### 17. Local Database
- **Room** database with entities: TrackEntity, PlaylistEntity, PlaylistTrackCrossRef
- DAOs with Flow support for reactive UI
- Destructive migration on schema change

### 18. UI / Design
- **Jetpack Compose + Material 3** (dynamic color)
- Light / Dark theme support
- Resso-style color palette (purple primary, teal accent)
- Bottom navigation bar (6 tabs)
- Top app bars, cards, buttons, sliders
- Edge-to-edge display (draw behind system bars)
- Splash screen with app icon
- Coil image loading for album art
- Lottie dependency included (ready for animations)

---

## 📦 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.8 |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| DI | Hilt |
| Audio | ExoPlayer 2.19.1 |
| Images | Coil 2.6.0 |
| Animations | Lottie Compose 6.2.0 |
| Database | Room 2.6.1 + Flow |
| Preferences | DataStore |
| Background work | WorkManager 2.9.0 |
| Networking | Retrofit 2.9.0 + Gson + OkHttp |
| Coroutines | kotlinx-coroutines 1.7.3 |
| Firebase | Auth, Messaging, Instance ID, Analytics, Perf |
| Billing | Google Play Billing 6.2.1 |
| Chromecast | Cast Framework 21.4.0 |
| Compile SDK | 34 (Android 14) |
| Min SDK | 24 (Android 7.0) |

---

## 📁 Project Structure

```
app/src/main/java/com/ressoclone/app/
├── di/                 # Hilt modules (AuthModule, RetrofitClient)
├── data/
│   ├── local/          # Room database (entities, DAOs, AppDatabase)
│   ├── model/          # Data models (Track, Playlist, Podcast, Comment, SocialUser, User, Lyrics)
│   ├── remote/         # Retrofit API service, LyricsService, clients
│   ├── repository/     # MusicRepository, AuthRepository, BillingRepository, LyricsRepository
│   └── worker/         # WorkManager DownloadTrackWorker
├── domain/
│   └── usecase/        # 20+ use cases (GetFeaturedTracks, SearchTracks, ToggleDownload, FollowUser, GetComments, GetLyrics, InitBilling, PurchaseSubscription, etc.)
├── player/             # ExoPlayer manager, foreground service, media button receiver, ChromecastManager, Firebase services
└── ui/
    ├── auth/           # AuthScreen, AuthViewModel (Firebase Auth)
    ├── RessoTheme.kt   # Material 3 theme (light/dark)
    ├── MainActivity.kt # Single activity + Navigation Compose (12 routes)
    ├── BottomNavBar.kt # 6-tab bottom navigation
    ├── home/           # Home / For You screen
    ├── search/         # Search screen
    ├── library/        # Library / playlists
    ├── download/       # Downloads screen + ViewModel
    ├── player/         # Now-playing screen + ViewModel (with Chromecast + Lyrics buttons)
    ├── vip/            # Premium subscription screen + BillingViewModel
    ├── podcast/        # Podcasts screen + ViewModel
    ├── snippets/       # Short video screen + ViewModel
    ├── social/         # Social + Comments screens + ViewModels
    └── settings/       # Settings screen
```

---

## 🚀 How to Build

### 1. Install Android Studio
Download from: https://developer.android.com/studio

### 2. Configure Firebase
1. Go to https://console.firebase.google.com/
2. Create a new project
3. Add an Android app with package name `com.ressoclone.app`
4. Download `google-services.json` and replace `app/google-services.json`
5. Enable Authentication (Anonymous, Google, Facebook) in Firebase Console
6. Add your SHA-1 certificate fingerprint to Firebase project settings

### 3. Configure Google Play Billing
1. Go to https://play.google.com/console/
2. Create an app and set up in-app products/subscriptions
3. Create subscription SKUs: `resso_vip_monthly`, `resso_vip_yearly`
4. Update the SKU IDs in `BillingRepositoryImpl.kt`

### 4. Configure Genius API (Lyrics)
1. Go to https://genius.com/api-clients
2. Create an API client and get an access token
3. Replace `YOUR_GENIUS_API_ACCESS_TOKEN` in `LyricsService.kt`

### 5. Open & Build
1. Launch Android Studio → **File → Open**
2. Select the `RessoClone/` folder
3. Wait for Gradle sync
4. Connect an Android device or create an emulator
5. Click **Run** (Shift+F10)
6. **Build → Build Bundle(s) / APK(s) → Build APK(s)**

---

## 🔧 Customizing

- **Change music**: Edit `data/repository/MusicRepositoryImpl.kt` or wire Retrofit `ApiService` to your backend
- **Change branding**: Edit `res/values/colors.xml`, `res/drawable/ic_launcher_*.xml`, `res/values/strings.xml`
- **Add real lyrics**: Implement full lyrics fetching in `LyricsService` (Genius API doesn't provide full text directly)
- **Add Lottie animations**: Lottie Compose 6.2.0 is already in dependencies. Add `.json` files to `res/raw/`

---

## ⚖️ Legal Notice

This is an **original open-source project** inspired by Resso's UI/UX patterns. It does **not** use Resso's code, APIs, music catalog, or trademarks. Use only legally licensed music and your own branding/assets.

---

## 📄 License

MIT License
