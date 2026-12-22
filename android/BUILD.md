# Build and test

The browser and Android editions use the same 60 Hz simulation. The TV package uses Java, Android Canvas, SoundPool, MediaPlayer and SharedPreferences. It includes the game’s graphics, fonts and sounds and runs offline.

## Windows development environment

This release was built on Windows with Node 22.20, Temurin JDK 17, Android SDK platform 35, build tools 35.0.0, and platform tools. The minimum Android API is 31.

[env.ps1](env.ps1) honours `JAVA_HOME` and `ANDROID_HOME`. On the original PC it can also locate the installed JDK and SDK in the beSinffaJewled toolchain directory. The setup is session-local. Gradle and Android Studio are optional.

On a new PC install a JDK 17, Node 22 and the [Android SDK command-line tools](https://developer.android.com/studio#command-tools). Install the following components with sdkmanager and set the two environment variables to the JDK and SDK roots.

```powershell
sdkmanager.bat "platforms;android-35" "build-tools;35.0.0" "platform-tools"
sdkmanager.bat "emulator" "system-images;android-31;android-tv;x86"
```

The second line is only needed for emulator testing. The emulator also needs Windows virtualisation support. See [Android TV app development](https://developer.android.com/training/tv/get-started/create) and [controller support](https://developer.android.com/training/tv/get-started/controllers).

## Development

Run from the project root.

```powershell
npm.cmd ci
npm.cmd run build
npm.cmd test
npm.cmd start
```

The packaged graphics and sounds are included. Only artwork generation and emulator screenshot checks need Sharp. Use `npm.cmd run assets` after changes to [the artwork](../tools/art.cjs) or [sound generation](../tools/audio.cjs).

The JavaScript generator accepts the subset used between the markers in [Game.java](src/Game.java). Use explicit field initialisers, the provided floor helper for integer division and single-character literals for route symbols. Keep platform-specific behaviour behind [Port.java](src/Port.java). Run `npm.cmd run build` whenever the shared file changes. The tests fail if the generated module is stale.

The tests use real input sequences. A route planner starts each stage with the selected sister, finds a path to all three bones and the finish, and passes the same button presses to a separate JDK build. They compare movement and health, coins, checkpoints, collected bones and boss damage every 47 ticks. Four texture tests trace the rendered crop of the same platforms as the camera pans.

## APK builds

```powershell
npm.cmd run android -- -CompileOnly
npm.cmd run android
npm.cmd run tv:test
```

[build.ps1](build.ps1) compiles resources with aapt2, Java with javac, classes to DEX with D8, aligns the APK and signs it. The unsigned option prints the temporary output directory. The signed command verifies alignment, signature and uncompressed audio before writing the [release](../android-release) and checksum.

The signing identity lives in the original Windows user’s local app data under `SniffioSisters\signing`. It is separate from the other games. Keep the signing identity private and back it up securely. Its password is protected by Windows DPAPI for the current account. Use `npm.cmd run android -- -InitKey` only to create an independent first signing identity. That key cannot update the installed original game. The installer checks the original signing certificate. See [Android signing](https://developer.android.com/tools/apksigner) and [ADB installation options](https://developer.android.com/tools/adb).

For an update, retain the package ID, signing key and save format. Increment versionCode and versionName in [AndroidManifest.xml](AndroidManifest.xml). Check the installed app UID and checksum after installation.

[test-emulator.ps1](test-emulator.ps1) creates a dedicated 1080p TV AVD under `build/avd`, verifies that it is API 31, installs the release, tests controls and settings, and shuts the emulator down. The emulator runs without speaker output. The test checks successful decoding of all effects and the first music track. Screenshots are saved in `build/tv-*.png`.

## ChatGPT Site

The Site repository contains the static game in `site/dist`. The public build needs no application server, external API or user account. After any source change, regenerate the module, run the tests and publish the tested static directory through Sites. The portable source archive excludes the Site’s repository metadata, deployment identity, device addresses, local build products and private signing material.
