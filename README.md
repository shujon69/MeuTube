# MyTube — Android starter app

A simple Android app that plays YouTube videos through YouTube's embedded player.

## Features
- Paste a YouTube video URL or 11-character video ID and tap **PLAY VIDEO**.
- Search videos using YouTube in the browser.
- Simple dark interface.
- GitHub Actions builds an APK automatically.

## Important
- This app does **not** block, hide, or bypass YouTube advertisements.
- Playback follows YouTube's player, video-owner settings, and terms.
- Some videos may not allow embedded playback.
- Search opens YouTube in your browser; copy a video's link and paste it into MyTube.
- This is an independent project and is not affiliated with YouTube or Google.

## Build an APK on GitHub (no Android Studio needed)
1. Create a new **public** repository on GitHub (example: `mytube-android`).
2. Open the repository and choose **Add file → Upload files**.
3. Extract this project ZIP on your computer, then upload all its files and folders (not the ZIP itself).
4. Commit the files to the `main` branch.
5. Open the **Actions** tab and wait for **Build Android APK** to finish.
6. After the workflow finishes, open the repository's **Releases** section. The workflow publishes `app-debug.apk` there automatically.
7. Anyone can open **Releases**, download `app-debug.apk`, transfer it to an Android phone, and install it. Android may ask them to allow installation from that source.

## Build locally
Requires JDK 17 and Gradle:
```bash
gradle :app:assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## License
Original starter code is provided under the MIT License. YouTube and Android are trademarks of their respective owners.
