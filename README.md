# RSOUNDS

**RSOUNDS** is an Android music player project designed around a hybrid experience for local music and online sources.

> Project status: early development. The Android/Jetpack Compose foundation is in place. Local file selection and playback have been tested on-device with an M4A file. MediaSession notification controls, automatic MediaStore library scanning, track metadata, queue playback, and previous/next controls have now been added to the source and are awaiting CI build and on-device verification. Online providers, downloads, lyrics, equalizer, widgets and Android Auto are not implemented yet.

## Project goals

- Local music playback and library management.
- Online music sources through carefully selected provider integrations.
- Downloads and offline playback where source terms and permissions allow.
- Lyrics, playlists, queue, favorites and playback controls.
- Equalizer and audio effects where supported by the device.
- Widgets, notification controls and Android Auto in later milestones.

## Tech foundation

- Kotlin
- Android Gradle Plugin 9.1.1
- Gradle 9.3.1
- Jetpack Compose + Material 3
- AndroidX Media3 ExoPlayer and MediaSession playback service
- Minimum Android API 26 (Android 8.0)
- Compile SDK 37 (Android 17 preview platform); target SDK 36

## Build

The GitHub Actions workflow builds a debug APK on pushes to `main` and manual runs. Download it from the workflow run's **Artifacts** section after a successful build.

For local development, open this repository as a Gradle Android project in Android Studio with JDK 17. Install Android SDK Platform 37 from the Android 17 Preview channel and Android SDK Build Tools 36.0.0.

## Version

- versionName: `0.0.0`
- versionCode: `1`

## Build and release channels

See [docs/RELEASE_CHANNELS.md](docs/RELEASE_CHANNELS.md) for the planned Debug, Alpha, Beta, Nightly, and Stable distribution channels, APK/AAB strategy, and versioning rules. At this stage only the debug CI workflow is configured; a successful build has not yet been verified.

## Assets

See [assets](assets/README.md) for original RSOUNDS branding, icons, illustrations and Android integration notes.

## Development status

This is an early prototype. Local file playback has been confirmed by the developer; the newly added library scan, queue, notification and transport controls must still pass CI and device testing. Online music features are not ready.
