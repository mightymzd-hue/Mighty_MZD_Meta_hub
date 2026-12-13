# Mighty_MZD Meta hub

An early Android companion dashboard for Meta Quest headsets. The app builds as a sideloadable APK and saves headset, refresh-rate, world-scale, and classic-menu preferences.

## Current scope

- On first launch, asks whether you use Quest 2, Quest 3S, or Quest 3. You can change the model later with **Change headset** in Gameplay.
- Caps the refresh-rate slider to the selected model's documented standard rates (currently up to 120 Hz for all three).
- Saves the headset selection, refresh-rate choice, world-scale preference, and classic-menu choice locally. Slider changes save as you adjust them; the gameplay save button also saves the profile.
- Can launch The Ocular Migraine if it is already installed, or open its project page.
- Stores a classic-menu preference for later integration.

This build stores these choices as app preferences. It does not itself change the headset refresh rate, reboot Horizon OS, or restore the old Meta menu. World scale is a preference for a future compatible game integration; Quest has no documented system-wide world-scale setting. The classic-menu toggle currently records the preference only. The headset is chosen by the user rather than relying on headset model strings that can vary by OS build.

## Build

Open this folder in Android Studio or run `gradle assembleDebug` from a terminal with the Android SDK configured. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Related project

The Ocular Migraine: https://github.com/petermg/TheOcularMigraineMCP
