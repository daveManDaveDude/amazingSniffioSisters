# Amazing Sniffio Sisters

[**Play in a browser**](https://amazingsniffiosisters.davemandave.chatgpt.site/) · [**Download the signed Android TV APK (v1.0.0)**](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk) · [TV guide](android-release/INSTALL.md) · [Build and test](android/BUILD.md)

![Pippa and Nell in Amazing Sniffio Sisters](site/dist/assets/title.webp)

Run, leap and collect all 96 golden bones across eight worlds. Pippa jumps higher. Nell runs faster. Switch between the two pups during a run. This is a single-player adventure.

**Version 1.1.0** adds DualSense support and a controller check to the [browser game](https://amazingsniffiosisters.davemandave.chatgpt.site/) and [Android TV source](android/BUILD.md#apk-builds). Keep the stick held as you jump to carry your speed. The game pauses if the active controller disconnects.

The [v1.0.0 APK](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/tag/v1.0.0) is the earlier release for Android TV 12 or newer. It runs offline and predates the controller check. See [installation and updates](android-release/INSTALL.md#installer-and-updates) or [download the v1.0.0 checksum](https://github.com/daveManDaveDude/amazingSniffioSisters/releases/download/v1.0.0/Amazing-Sniffio-Sisters-TV.apk.sha256).

## Controls

**Using a PS5 controller?** [Pair it once and switch between TV and console](CONTROLLERS.md). In a browser, connect the controller to the device running the game, focus the page and tap a direction. Open **How to play → Controller check** to try the buttons without changing your progress.

[Print the one-page guide for all three games](output/pdf/DualSense-on-BRAVIA.pdf) or [reuse the Android and browser controls in a new game](GAMEPAD-KIT.md).

| Action | Keyboard | Sony remote | DualSense | Standard pad |
| --- | --- | --- | --- | --- |
| Navigate and select | Arrows and Enter | D-pad and OK | Stick or D-pad, × Cross | D-pad and A |
| Run | Left/Right or A/D | Left/Right | Left stick or D-pad | Left stick or D-pad |
| Jump | Hold Space, Z or Up | OK or Up | × Cross | A |
| Switch sisters | X or Down | Down | □ Square | X |
| Pause or resume | P | Back, then OK | Options | Start |
| Back | Escape | Back | ○ Circle | B |
| Change graphics | G or the screen icon | Pause, then Up | △ Triangle | Y |
| Sound | M or the speaker | Pause, then Up and Right twice | Pause menu | Pause menu |
| Full screen | F in supported browsers | Automatic | Browser button | Browser button |

Hold Cross for a high jump or release it early to hop. Let go of the stick to slow down in the air. After a disconnect, reconnect and press Options, or press OK on the remote.

**Playing on a phone** works best in landscape. Tap Play and hold a direction with one thumb. Tap or hold the jump button with the other. Tap the pup in the top left to switch.

**Playing on a remote** works one button at a time. Release a direction and quickly press OK. The game carries your momentum through the jump. Tap the opposite direction to steer in mid-air.

## The route

Each world has three adventure stages and one crown stage. The portal unlocks the next stage. To open the last portal in each world, land on the boss’s crown until all its hearts are gone.

| World | Watch for | Crown |
| --- | --- | --- |
| 1 · Breezy Bluffs | Paw crates, spring pads and grassy ledges | Bramble |
| 2 · Coral Coast | Sliding ferries and crabs | Captain Claw |
| 3 · Fernwood | Flying stingers and canopy lifts | Queen Buzz |
| 4 · Amber Canyon | Crumbling ledges and spikes | Rollo |
| 5 · Frostfall | Slippery landings | Frostfang |
| 6 · Glowstone | Pairs of moving lifts | Geode |
| 7 · Clockwork Sky | Conveyor belts and airships | Tick Tock |
| 8 · Ember Keep | Fireballs and volcanic gaps | Emberwing |

* Spring up from red pads. Hit wooden paw crates from underneath to find a heart or a shield. The shield absorbs one enemy or hazard hit.
* Jump on enemies. Give spikes and fireballs a wide berth. Follow the coins to the high routes for the three optional bones in each stage.
* Each stage has three automatic checkpoint bells. Passing one restores three hearts and saves your stage, bone collection and coins at the bell. A fall or the loss of all hearts returns you to the last bell. Retries are unlimited.
* **Continue** loads your most recently played stage. **Stages** lets you revisit unlocked stages. Finishing a stage adds newly found bones to your collection and saves your best coin total. **Restart stage** clears that stage’s active checkpoint and starts it from the beginning.
* Progress and preferences are local. The public site, the development preview and each TV have separate saves. Clearing site data or removing the app deletes its local save.

## Run it locally

With Node.js 22 installed, run these commands and open [127.0.0.1:4764](http://127.0.0.1:4764/). Windows users can use `npm.cmd`. The preview serves the same static files as the public site.

```sh
git clone https://github.com/daveManDaveDude/amazingSniffioSisters.git
cd amazingSniffioSisters
npm start
```

For the test suite, install JDK 17 and run `npm test`. Building the native TV app also needs the [Android SDK tools](android/BUILD.md).

## Source

* [Gamepad kit for future games](GAMEPAD-KIT.md) explains the Android and browser adapters, their button mapping and how to handle lost connections.
* [Game.java](android/src/Game.java) contains stage layouts, input, animation, physics, checkpoint logic and drawing commands. [GameActivity.java](android/src/GameActivity.java) implements the native Android Canvas and audio interface. No WebView or network permission is needed.
* [tools/browser.mjs](tools/browser.mjs) turns the portable subset of the Java source into [game.mjs](site/dist/game.mjs). Edit Game.java and run `npm run build`. The browser-specific Canvas, storage, input and audio implementation is [browser.mjs](site/dist/browser.mjs).
* [Art and prompts](art/README.md) and the [texture packer](tools/art.cjs) supply the artwork. [The sound generator](tools/audio.cjs) synthesises 13 effects and eight original music tracks. To regenerate these assets, run `npm ci` and `npm run assets`.
* [Lilita One](https://github.com/google/fonts/tree/main/ofl/lilitaone) and [Jersey 10](https://github.com/google/fonts/tree/main/ofl/jersey10) are bundled under their respective SIL Open Font Licences in [assets](site/dist/assets).
* The [test suite](tests) replays complete games in JavaScript and Java, checks checkpoints, TV controls, touch input, music files and the camera-independent placement of platform textures. See the [build notes](android/BUILD.md).
