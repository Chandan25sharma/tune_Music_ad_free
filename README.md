<div align="center">

# Tunes

**An ad-free music player for Android. Plays the music on your phone offline, and streams free music online.**

![Version](https://img.shields.io/badge/version-1.0.0-1ed760)
![Platform](https://img.shields.io/badge/platform-Android%205.1%2B-3ddc84)
![Capacitor](https://img.shields.io/badge/Capacitor-6-119eff)
![Ads](https://img.shields.io/badge/ads-none-black)

</div>

---

## About

Tunes is a lightweight music player with a familiar, Spotify-style interface. It has no ads, no account, no tracking and no subscription.

- **Offline:** Tunes finds every song already stored on your phone and plays it straight from storage, with no internet needed.
- **Online:** you can search and stream songs from [Audius](https://audius.co) and, optionally, [Jamendo](https://www.jamendo.com). Both are free, legal music platforms with no ads.

## Release v1.0.0

The first public release.

### Features

#### Library (offline)
- **Finds songs automatically.** Every music file on the device appears on first launch, with no manual import.
- **Plays from storage.** Songs play straight from where they are stored, so they take no extra space.
- **Shows song details.** Each song shows its title, artist, length and album art when the file has it.
- **Accepts extra files.** "Add files" imports songs that are not in the phone's music folder; you can remove these later.
- **Picks up new songs.** Songs you download later appear the next time you open the app.

#### Online streaming
- **Trending.** Trending songs load as soon as you open the Online tab.
- **Search.** Search for songs, artists, bands or singers. Matching artists show first as round cards, sorted by followers, with verified badges.
- **Artist pages.** Tap an artist to see their photo, follower count and most-played songs, with a Play button.
- **Jamendo (optional).** Adds about 600,000 more free, legal songs. Get a free client ID at [developer.jamendo.com](https://developer.jamendo.com), open the **Settings** tab, paste the Client ID and tap **Save**. The app checks the ID before turning Jamendo on. Search, genres, artist pages and downloads then cover both catalogues, mixed together.
- **Genres.** Browse what's trending in Pop, Hip-Hop/Rap, Electronic, R&B/Soul, Rock, Lo-Fi, Latin, Jazz and more.
- **No ads.** Streaming has no ads and needs no sign-in.
- **Offline fallback.** Without internet, the app says so and your library keeps working.
- **Download for offline.** Tap the download icon on any online song, in a list or the full-screen player. A percentage shows progress, then a green tick. Downloaded songs, with their artwork, appear in your Library and play with no internet. Remove one with ✕ in the Library.

#### Player
- **Full-screen player.** It shows large album art, a seek bar with elapsed and total time, and a background colour that changes with each song.
- **Opening and closing.** Tap the mini player to open it; tap the arrow, swipe down or press Back to close it.
- **Mini player.** It stays above the tabs with a live progress line, a like button and play/pause.
- **Playback controls.** Play/pause, next, previous, shuffle and repeat are available.
- **Restart on Previous.** Pressing Previous after the first 3 seconds of a song restarts it.

#### Background playback and media controls
- **Keeps playing in the background.** Music continues with the screen off or while you use other apps.
- **Media notification.** It shows album art and Previous, Play/Pause and Next buttons.
- **Lock-screen controls.** The lock screen shows artwork and a seek bar you can drag.
- **Headset buttons.** Headset and Bluetooth buttons are supported through the system media session.

#### Liked songs
- **One-tap like.** Tap the heart on any song, in a list, the mini player or the full-screen player.
- **Mixed sources.** Liked Songs holds both offline and online songs in one list.
- **Saved likes.** Likes are kept on the device between sessions.

#### Queue
- **Current queue.** The Queue tab shows the songs queued from the list you started playing.
- **Quick access.** You can open the queue straight from the full-screen player.

#### Design
- **Dark theme.** The interface is dark and modelled on modern streaming apps.
- **Vector icons.** All icons are drawn as vectors, in the app and in the notification.
- **Responsive layout.** Phones get bottom tabs; tablets and desktops get a sidebar and a full player bar.
- **Edge-to-edge support.** The layout respects screen notches and gesture areas.

### Privacy

- **No ads, analytics or trackers.** None are included.
- **No account.** Nothing is required to sign up for.
- **Local data only.** Your library and liked songs stay on your device.
- **Network use.** The internet is used only when you open the Online tab, which contacts Audius and, if enabled, Jamendo.

## Installation

### Install the APK

1. Download `app-release.apk` from the [Releases](../../releases) page, or build it yourself (see below).
2. Copy it to your phone and open it.
3. If Android asks, allow **Install unknown apps** for your file manager or browser.
4. On first launch, allow:
   - **Music and audio**, so Tunes can list your songs.
   - **Notifications**, so the player controls appear (Android 13 and later).

### Permissions

| Permission | Why |
|---|---|
| `READ_MEDIA_AUDIO` / `READ_EXTERNAL_STORAGE` | To find the music on your device |
| `INTERNET` | To stream songs from Audius and Jamendo |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | To keep playing in the background |
| `POST_NOTIFICATIONS` | To show the media notification |
| `WAKE_LOCK` | To stop playback cutting out while the screen is off |

## Building from source

### Requirements

- Node.js 18 or later
- JDK 17
- Android SDK, with `ANDROID_HOME` set

### Steps

```bash
git clone <repo-url> tunes
cd tunes
npm install
npx cap sync android
cd android
./gradlew assembleDebug
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

### Signed release build

1. Create a signing key (one time only):
   ```bash
   cd android
   keytool -genkeypair -v -keystore tunes-release.keystore -alias tunes -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Create `android/keystore.properties`:
   ```properties
   storeFile=../tunes-release.keystore
   storePassword=<your password>
   keyAlias=tunes
   keyPassword=<your password>
   ```
3. Build:
   ```bash
   ./gradlew assembleRelease
   ```

The signed APK is written to `android/app/build/outputs/apk/release/app-release.apk`.

> Both `keystore.properties` and `*.keystore` are git-ignored. Back up your keystore: Android only installs updates that are signed with the same key.

To install it on a connected phone with USB debugging turned on:

```bash
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

### Previewing in a browser

The interface is one HTML file, so you can open `www/index.html` in a desktop browser to try it.

- **Works in the browser:** online streaming, "Add files", liked songs and the queue.
- **Android only:** reading the device library and the media notification.

## Project structure

```
tunes/
├── www/
│   └── index.html                  # Whole web app: UI, player, library, Audius client
├── android/
│   └── app/src/main/
│       ├── AndroidManifest.xml     # Permissions, foreground service
│       ├── java/com/tunes/player/
│       │   ├── MainActivity.java   # JS bridge: device music scan, player state → native
│       │   └── PlaybackService.java# Media session, notification, background playback
│       └── res/drawable/           # Notification icons (vector)
├── capacitor.config.json
└── package.json
```

### How it works

- **UI.** The interface is plain HTML, CSS and JavaScript, with no framework and no build step. Capacitor wraps it in an Android app.
- **Device library.** `MainActivity` queries Android's `MediaStore` for music files and passes the list to the web layer through a JavaScript interface. Songs are played through Capacitor's content-URI bridge, so files are never copied.
- **Background playback.** On every play, pause, seek or track change, the web player sends its state to `PlaybackService`. This foreground service runs a `MediaSession` and a `MediaStyle` notification. Button presses go back to the web player through `evaluateJavascript`.
- **Streaming.** Songs come from the public Audius API (`api.audius.co`, no key) and the Jamendo API (`api.jamendo.com/v3.0`, free client ID). Results from both are fetched in parallel and interleaved; if one source fails, the other still shows.
- **Storage.** Liked songs are stored in `localStorage`. Imported files and downloaded songs (audio plus artwork) are stored in IndexedDB inside the app.

## Known limitations

- **Catalogue.** Audius and Jamendo are mostly independent artists; most major-label songs are not available on either.
- **Rescanning.** The device library refreshes when the app opens. Songs added while the app is running appear after you reopen it.
- **Battery restrictions.** Some phone brands (Xiaomi, Oppo, Vivo and others) close background apps aggressively. If playback stops with the screen off, set Tunes to **No restrictions** in the phone's battery settings.

## Roadmap

- Playlists
- Sleep timer
- Equalizer
- Browsing the library by album, artist and folder

## Contributing

Issues and pull requests are welcome. Please keep changes small and focused.

## Disclaimer

Tunes plays audio files you already have on your device and streams from Audius through its public API. It does not download from, rip or bypass any other service. You are responsible for having the rights to the music you play.

## License

MIT
