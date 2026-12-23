# Amazing Sniffio Sisters for Sony BRAVIA

Version **1.1.0** runs offline on Android TV 12 and newer. Open **Apps** and select **Amazing Sniffio Sisters**. Look for the two pups with pink and teal scarves.

![Android TV title screen](Title.jpg)

## PS5 controller

Use [the room setup guide](../CONTROLLERS.md) to pair a DualSense directly to the TV in its own slot. No Bluetooth or network permission is needed by this game. Open **How to play → Controller check**. The yellow controls show held buttons and the caption tells you what the last button does. Circle goes back.

![DualSense layout with Right and Cross held together](Controller.png)

Run with the left stick or D-pad. Tap Cross for a short jump, or hold it for height. Square switches sisters, Triangle changes graphics and Options pauses or resumes. If the controller disconnects you can resume with the remote. The controller check requires the 1.1.0 build or later.

## First run with the remote

1. Press **OK** on Play. Move with Left and Right.
2. Press **OK** or **Up** to jump. For a running jump, release Right and press OK straight away. You can also hold Right and jump if your controller sends both buttons.
3. **Down** changes sisters. Pippa jumps higher and Nell runs faster.
4. Pass a bell to save your progress. Jump on enemies, hit paw crates from below, collect the golden bones and enter the blue portal.
5. Press **Back** to pause. From Resume, press Up to reach Modern, then Right for Retro or Right again for sound. Press OK to select. Down returns to Resume.
6. Back from the pause screen returns to the title. Back from the title closes the app. Choose Continue to pick up at the last bell.

| Modern | Retro |
| --- | --- |
| ![Modern play](Modern.jpg) | ![Retro play](Retro.jpg) |

## Installer and updates

The original public release below is v1.0.0. Use the signed 1.1.0 APK from the current build for the controller features.

[**Download the signed APK (v1.0.0)**](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk) · [SHA-256 checksum](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk.sha256) · [Release notes](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/tag/v1.0.0)

For a manual installation, copy the signed APK to a USB drive, open it with a TV file manager that supports APKs and follow the TV’s installation prompts. If a previous version is installed, use **Update** to preserve saved progress. Each TV keeps its own progress. The browser has a separate save.

For an enrolled TV with authorised ADB access, use the APK and its checksum from the **same version as the checkout**. The installer on `main` expects 1.1.0. For the download above, use the [v1.0.0 checkout](https://github.com/daveManDaveDude/amazingSniffioSisters/tree/v1.0.0) and put both files in `android-release`. Never install an older version over a newer one.

Close the game and run this from the repository root on Windows. Enter the address without a port and the exact model shown in the TV’s About screen.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\android\install.ps1 -Address (Read-Host 'TV IPv4 address') -ExpectedModel (Read-Host 'TV model') -CheckOnly
```

Remove `-CheckOnly` to install. [install.ps1](../android/install.ps1) checks the model, power state, signature and version. It skips sleeping TVs. After installing, it checks the installed APK hash and launcher without opening the game.

To build your own copy, follow the [build instructions](../android/BUILD.md).

The package ID is `uk.co.davemandave.sniffiosisters.tv`. Its release certificate SHA-256 digest is `80d94a9d67703aba0116623c68b91f4390dfb3a75572c6b435ffcf4ac58ed8f5`.
