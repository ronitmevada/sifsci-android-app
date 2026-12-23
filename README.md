# Island Quest 3D

A low-poly third-person island adventure for Android, built with libGDX.

## Play
Move around the island, collect all 8 energy crystals, avoid the red hazard rocks, then reach the glowing portal.

- Landscape Android game
- 3D low-poly world, player, trees, crystals, hazards and portal
- Keyboard controls for desktop testing
- Touch movement zone and jump button
- Crystal counter and portal unlock objective

## Build an APK
The GitHub Actions workflow builds a fresh debug APK on every push to `main` and on manual dispatch.

1. Open **Actions** in this repository.
2. Select **Android APK**.
3. Run workflow, or push a commit.
4. Download the `island-quest-debug-apk` artifact from the completed run.

Local build (JDK 17 + Android SDK required):

```bash
gradle :android:assembleDebug
```

APK output: `android/build/outputs/apk/debug/android-debug.apk`

## Controls
- Touch: hold the lower-left area to move; tap the lower-right jump button to jump.
- Keyboard: WASD / arrow keys to move, Space to jump, Esc to pause.

This project uses procedural geometry and does not require external game assets.
