# 100 Doors: Think Different

Android MVP v0.1.0 by Kutija. A playful offline puzzle game: the obvious answer is rarely the answer.

20 playable doors; 100 planned. Kotlin + Jetpack Compose, local progress, three hints per level, achievements, touch and sensor puzzles.

## Build

JDK 17, Android SDK 36, Gradle 8.11.1. Run `gradle :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease`. Debug APK and unsigned release AAB will be available from successful [GitHub Actions runs](../../actions). The release AAB requires signing before publishing.

Prototype: ads and premium are not enabled. Android device testing is pending.
