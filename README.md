# LIFE LEVELING

Anime-inspired offline RPG life tracker for Android.

## Current MVP
- Player XP, levels, coins and rank progression
- Daily quest checklist and custom quest creation
- Focus timer (25-minute sessions) and reward claim
- Water tracker
- Manual workout repetition counter
- Journal with automatic local saving
- Dark neon interface for Android phones

## Build APK
Every push to `main` starts the GitHub Actions workflow **Build Android APK**.
Open the repository's **Actions** tab, select the latest successful run, and download the artifact named `LifeLeveling-debug-apk`. Install the APK on your Android phone.

## Important limitations
This is an offline MVP, not the final cloud-connected product. It does not yet include camera-based exercise recognition, real alarm scheduling/notifications, AI services, community accounts, cloud sync, or encrypted backup. The focus timer is in-app and does not run as a background alarm. Test the generated APK on a device before relying on it.

Package: `com.lifeleveling`

<!-- Build trigger requested 2026-12-23 -->