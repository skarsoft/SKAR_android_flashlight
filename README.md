# SKAR_android_flashlight

A simple Android flashlight app with two light sources:

- **Main light**: the rear camera flash LED (torch mode). It needs no camera
  permission.
- **Screen light**: fills the whole screen with a color you choose, at the
  brightness you choose. Tap anywhere to close it.

It also includes a **Quick Settings tile**, so you can toggle the torch from the
notification shade without opening the app.

## Features

- Toggle the camera flash on and off. The button stays in sync when the torch
  is switched from the system or another app.
- Screen light with 12 preset colors (white, warm white, candle, red, …) or a
  custom RGB color.
- Adjustable screen-light brightness (1–100%).
- Color and brightness are remembered between launches.

## Download

Get `SKAR_android_flashlight.apk` from the [Releases](../../releases) page and open it on your
phone. You may need to allow installing apps from your browser or file
manager.

## Requirements to build

- Android Studio (Koala or newer), **or** command-line: JDK 17 and the
  Android SDK (compileSdk 34) with `ANDROID_HOME` set / `local.properties`
  pointing at it.
- This repository does not include `local.properties` (it's machine-specific
  and gitignored). Opening the project in Android Studio generates it
  automatically. For command-line builds, create it yourself:

  ```bash
  echo "sdk.dir=/path/to/Android/Sdk" > local.properties
  ```

Runs on Android 7.0 (API 24) and newer.

## Build & install

```bash
./gradlew assembleDebug
./gradlew installDebug   # with a device/emulator connected
```

To build the release APK (`app/build/outputs/apk/release/SKAR_android_flashlight.apk`):

```bash
./gradlew assembleRelease
```

The release APK is signed with the Android debug key, so it installs without
any extra setup. A copy built on a different computer is signed with that
computer's debug key and won't install as an update over this one.

## Run unit tests

```bash
./gradlew testDebugUnitTest
```

Covers `LightSettings`: color packing/unpacking and brightness clamping.

## Using the app

1. Tap **Main light** to turn the camera flash on or off.
2. Tap **Screen light** to fill the screen with light; tap anywhere to close it.
3. Open **Options** to pick the screen-light color and brightness, and use
   **Test screen light** to preview it.
4. To add the tile: pull down the notification shade twice, tap the
   pencil/edit icon, and drag the **Flashlight** tile into your active tiles.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
