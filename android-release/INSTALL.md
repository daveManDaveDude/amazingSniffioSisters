# Amazing Sniffio Sisters for Sony BRAVIA

Version **1.0.0** runs offline on Android TV 12 and newer. Open **Apps** and select **Amazing Sniffio Sisters**. Look for the two pups with pink and teal scarves.

![Android TV title screen](Title.jpg)

## First run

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

[**Download the signed APK (v1.0.0)**](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk) · [SHA-256 checksum](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk.sha256) · [Release notes](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/tag/v1.0.0)

For a manual installation, copy the signed APK to a USB drive, open it with a TV file manager that supports APKs and follow the TV’s installation prompts. If a previous version is installed, use **Update** to preserve saved progress. Each TV keeps its own progress. The browser has a separate save.

For an enrolled TV with authorised ADB access, save the APK and checksum in this directory. [install.ps1](../android/install.ps1) checks the model and power state, validates the signature and version, then checks the installed APK hash and launcher. It never launches the game. Supply the target’s address and exact model. Add `-CheckOnly` to inspect readiness without installing.

To build your own copy, follow the [build instructions](../android/BUILD.md).

The package ID is `uk.co.davemandave.sniffiosisters.tv`. Its release certificate SHA-256 digest is `80d94a9d67703aba0116623c68b91f4390dfb3a75572c6b435ffcf4ac58ed8f5`.
