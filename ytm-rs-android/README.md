# ytm-rs Android port — mobile UI preview

This is an early Android Studio project for a mobile-first Android port of [grapedjuice/ytm-rs](https://github.com/grapedjuice/ytm-rs). The current milestone is a redesigned Jetpack Compose interface, not a functional YouTube Music client or installable release APK.

## Current UI milestone

- AMOLED dark theme with red accent
- Home feed concept with quick picks, mood shelves and recent tracks
- Explore/search screen concept
- Library screen concept
- Mini-player and expanded Now Playing screen
- Bottom navigation and touch-first layouts

The content is sample UI data. Search, sign-in, queue, lyrics, downloads and playback controls are not connected to the original Rust engine yet. The Rust JNI crate remains a boundary placeholder.

## Upstream integration status

The upstream project is a desktop application built around `eframe`/`egui`, `rodio`, `wry` and desktop OS integrations. A real Android port still needs a dedicated Android entry point, an Android audio output implementation, foreground media-session service, Android-compatible sign-in/token storage, and selective reuse/adaptation of upstream YouTube Music API, stream, lyrics, model and playback logic. Desktop-only facilities (tray, global hotkeys, desktop keyring, desktop webview login, and window management) need Android equivalents or exclusions.

The upstream project declares `GPL-3.0-only`. Any combined derivative must retain the required license notices and comply with GPL-3.0 when distributed.

## Build requirements

- Android Studio with Android SDK platform 35
- JDK 17+
- Android Gradle Plugin 8.7.3 / Gradle 8.9+ wrapper
- For the future native Rust layer: Rust toolchain, Android NDK and `cargo-ndk`

Open this directory in Android Studio and sync Gradle. This environment did not have Gradle or Android SDK installed, so the project has not been compiled or device-tested here.

## Next engineering milestones

1. Extract upstream backend modules behind a platform-neutral crate boundary.
2. Replace desktop `rodio` device output with Android-native audio output while retaining decoding/stream logic where compatible.
3. Implement `MediaSession` and a foreground playback service with notification, headset and lock-screen controls.
4. Implement Google/YouTube Music sign-in and secure Android token storage.
5. Connect search, home, library, queue, lyrics, downloads and real playback to the UI.
6. Build and test on physical Android devices, including backgrounding, audio focus, Bluetooth and process death.
