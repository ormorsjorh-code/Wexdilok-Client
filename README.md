# Wexdilok Client — Android project

Kotlin + Jetpack Compose companion launcher for Minecraft Bedrock / PE.

## Build
GitHub Actions builds a debug APK on each push. Open the Actions tab and download the `WexdilokClient-debug-apk` artifact after a successful run.

Minimum Android: 8.0 (API 26). Build requires JDK 17 and Android SDK 35.

## Included
- Black/purple launcher interface.
- Launches the installed Minecraft Bedrock app (`com.mojang.minecraftpe`).
- File picker to hand a selected `.mcpack` or `.mcaddon` to Android/Minecraft.
- Compatibility notes for X-Ray, mob highlighting, coordinates, FPS and HUD.

This is a companion launcher, not a modified Minecraft APK. It does not inject into the game or claim unsupported features.

## Xelo source integration
The owner supplied an Xelo Client source archive for a possible GPL-3.0-compliant rebrand. That archive has not yet been imported into this repository; its upstream submodules and native dependencies need separate review before integration or an APK build.


Build workflow uses current Android SDK packages (`platform-tools`, Android 35 platform and build-tools 35.0.0).
