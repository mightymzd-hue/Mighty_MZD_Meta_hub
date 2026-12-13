# Mighty_MZD Meta hub

A clean two-tab Android companion hub for Meta Quest. This repository includes the sideloadable APK and a full Gradle project archive.

## Current features

- Gameplay tab with a model-limited refresh-rate slider and a world-scale preference slider.
- Save profile settings locally on the headset.
- Customisation tab with a saved preference for restoring the classic Quest menu.
- Open The Ocular Migraine if installed, or visit its project page.

## Current limits

This first build saves the profile and customisation preferences locally. It does not itself apply headset refresh rate, reboot Horizon OS, change world scale in games, or restore the classic system menu. The Ocular Migraine button opens that app to apply settings through its own authorized debugging setup. A world-scale value only affects a game if that game supports applying it.

## Files

- Mighty_MZD_Meta_hub.apk — debug-signed sideload APK.
- Mighty_MZD_Meta_hub-source.zip — Android Studio project, Java source, manifest, and Gradle Wrapper.

To build from source, unzip the source archive and run gradlew assembleDebug on Windows or open the project in Android Studio.

Ocular Migraine project: https://github.com/petermg/TheOcularMigraineMCP
