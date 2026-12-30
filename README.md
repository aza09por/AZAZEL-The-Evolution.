# AZAZEL: The Evolution — Android project

Native Android starter app built with Kotlin and Jetpack Compose, styled as a dark-fantasy RPG.

## Included in this starter build
- 19 development directions with starter subtopics and first quests.
- Dashboard, skill catalogue, skill detail, quest journal, and character profile.
- XP and completed-quest tracking.
- Local persistence with Android SharedPreferences.
- Optional Firebase Authentication + Cloud Firestore sync scaffold (not active until configured).

## Build an APK from a phone with GitHub Actions

1. Create a GitHub account and a new **public or private** repository.
2. Upload the contents of this project folder (`build.gradle.kts`, `settings.gradle.kts`, `app/`, `.github/`, etc.) to the repository root. Do not upload the outer ZIP itself as a single file.
3. Open the repository's **Actions** tab. If GitHub asks, enable workflows.
4. Select **Build AZAZEL APK** and tap **Run workflow**. A push to `main` also starts a build.
5. When the run finishes with a green check, open it and find **Artifacts** at the bottom. Download `AZAZEL-The-Evolution-debug-apk`.
6. Extract the downloaded artifact ZIP and install `app-debug.apk` on Android. Android may ask you to allow installs from that browser or file manager.

The workflow uses Java 17, Android SDK 35 and Gradle 8.9. It builds a debug APK for testing, not a Play Store release.

## Cloud sync

Cloud sync is optional and is not active in this starter build until a Firebase project is configured. Local progress is stored on the device and works offline.

## Current limitations

This is an initial playable foundation, not the finished RPG system. Starter quests currently use a simple completion action; AI grading, adaptive curriculum, full skill trees, streaks, and a complete achievement engine are not implemented yet.
