# Sudoku Master 22 — Android MVP

A native Android Sudoku starter app built with Kotlin and classic Android Views. It uses no internet permission and has Uzbek, Russian, and English UI text.

## Open and build
1. Install Android Studio (latest stable) and Android SDK Platform 35.
2. Extract this folder.
3. In Android Studio choose **Open** and select the `sudoku_master_22` folder.
4. Let Gradle sync complete (internet is needed once to download Gradle/Android Gradle Plugin if not cached).
5. Connect an Android phone with USB debugging enabled, or start an emulator.
6. Press **Run**.
7. To make an APK: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

APK output is normally at `app/build/outputs/apk/debug/app-debug.apk`.

## MVP notes
- New randomly generated puzzle, three difficulty presets, timer, mistake counter, number entry, clear, and board check.
- The puzzle generator creates a valid completed Sudoku then removes cells. This first MVP does not yet guarantee a unique solution for every generated puzzle.
- Progress is not persisted when the app closes. Notes, hints, sound, statistics, accessibility polish, and Play Store release signing are planned for later iterations.

## Build APK without installing Android Studio (GitHub Actions)
1. Create a new GitHub repository and upload the contents of this project folder to its root (the `.github` folder must be included).
2. Open the repository's **Actions** tab.
3. Select **Build Sudoku Master 22 APK** and press **Run workflow** (or wait for the build after pushing to `main`).
4. When the run completes, open it and download the `Sudoku-Master-22-debug-APK` artifact.
5. Extract the downloaded artifact; it contains `app-debug.apk`. Send that APK to the Android phone and install it.

This workflow creates a debug APK for testing. A separately signed release build is required before publishing to Google Play.
