# MediaSaver-Android

A Kotlin + Jetpack Compose Android starter app for managing downloads of media files from direct HTTP/HTTPS URLs and sources that explicitly permit downloading.

## Features in this starter

- Jetpack Compose + Material 3 interface
- Video/audio category selector
- Direct media URL input
- Android `DownloadManager` integration
- System download notification
- Download history stored locally
- Light/dark theme follows Android system setting
- YouTube URLs are intentionally rejected; use YouTube's official offline/download features

## Requirements

- Android Studio (a current stable version)
- JDK 17
- Android SDK Platform 36
- Android device or emulator running Android 8.0 (API 26) or newer

## Open and run

1. Download or clone this repository.
2. Open the `MediaSaver-Android` folder in Android Studio.
3. Allow Gradle to sync and install any missing Android SDK components.
4. Connect an Android device or start an emulator.
5. Press **Run**.

This repository does not include the Gradle wrapper JAR. Android Studio can open the project and configure Gradle; alternatively, generate a wrapper from the project root with an installed Gradle 8.13-compatible setup.

## How downloads work

Enter a direct HTTP/HTTPS URL that points to a downloadable file and choose Video or Audio. Android's system `DownloadManager` handles the transfer and displays its own notification. Files are saved to the device's public Downloads folder.

The category selector is a label only: this starter does not convert formats, extract audio from video, or scrape streaming platforms. A web page URL is not necessarily a direct media-file URL.

## Legal and platform note

Only download content you own, have permission to download, or that the source explicitly makes available for downloading. This app does not download or extract content from YouTube URLs and does not bypass access controls, DRM, subscriptions, or platform restrictions. Use YouTube's official offline/download functionality where available.

## Package

`com.mediasaver.app`

## License

Choose a license before publishing or distributing this project.
