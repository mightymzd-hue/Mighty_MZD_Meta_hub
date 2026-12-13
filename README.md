# Mighty_MZD Meta hub

An Android companion dashboard for Meta Quest. This repository includes the sideloadable APK and Android Studio project source.

## Current features

- First launch asks you to select Quest 2, Quest 3S, or Quest 3. Change the headset later using **Change headset** in the Gameplay tab.
- The refresh-rate slider is limited to the model's supported standard choices, up to 120 Hz.
- Headset selection, refresh-rate preference, and world-scale preference save locally as you change them. The **Save gameplay profile** button also saves the profile.
- The Customisation tab saves your classic-menu preference.
- Open The Ocular Migraine if it is installed, or visit its project page.

## Current limits

This version saves preferences only. It does not apply refresh rate or reboot Horizon OS. The world-scale value is a preference; each game needs its own support to apply it. The classic-menu toggle currently saves your choice but does not restore the system menu. The Ocular Migraine app is separate and is not integrated as a settings backend.

## Downloads

- [Mighty_MZD_Meta_hub-v0.2.apk](Mighty_MZD_Meta_hub-v0.2.apk) — debug-signed sideload APK.
- [Mighty_MZD_Meta_hub-source-v0.2.zip](Mighty_MZD_Meta_hub-source-v0.2.zip) — complete Gradle project archive.

To build from source, unzip the source archive and run `gradlew assembleDebug` on Windows or open the project in Android Studio.

Ocular Migraine project: https://github.com/petermg/TheOcularMigraineMCP
