# DualSense on two BRAVIA TVs

Pair each controller with the TV in its own room once. Any compatible game on that TV can use it. A PS5 can stay off while you play a native TV game.

## First time in each room

1. On the PS5, check **Settings → Accessories → Controller (General) → DualSense Wireless Controller Device Software**. Apply any offered controller update. [Sony’s controller update guide](https://www.playstation.com/en-gb/support/hardware/dualsense-controller-support/)
2. Keep the PS5’s existing slot. If the PS5 is the first and only device the controller has been paired with, it should be in slot 1. Use a known free slot for the TV. Choosing an occupied slot replaces its pairing.
3. Unplug the controller. If the lights are on, hold PS until they go out. Put just one controller in pairing mode at a time.
4. With the TV remote, open **Settings → Remotes & accessories → Pair accessory**. Some BRAVIA menus show **Bluetooth settings → Add device**. [TV pairing guide](https://support.google.com/googletv/answer/10049908?hl=en-GB) · [BRAVIA menu variants](https://www.sony.co.uk/electronics/support/articles/00135146)
5. If slot 2 is free, hold **Circle first, then PS** together for **over 5 seconds**. Wait for the lights to flash twice. Choose the controller you just put in pairing mode and confirm on this TV. Cancel if you cannot identify it. Two player lights indicate slot 2.
6. Exit pairing settings. Use the controller’s D-pad to move around the TV home screen, then open **Amazing Sniffio Sisters → How to play → Controller check**. Try the left stick, D-pad, Cross, Square, Triangle and Options. Circle exits the check. No progress or graphics settings change during the check.
7. Repeat with the second TV and its own controller. The slot numbers belong to each controller, so both can use the same arrangement.

## Switch rooms or return to the console

With the destination on and the USB cable disconnected, hold the face button for the desired slot and PS together for **about 3 seconds**. Release at the blink. Holding longer than five seconds starts pairing. Pressing PS alone reconnects to the last device. Pause or leave your game before switching.

| Slot | Hold with PS | Suggested use if free |
| --- | --- | --- |
| 1 | △ Triangle | Existing PS5 if it was the first pairing |
| 2 | ○ Circle | TV in the same room |
| 3 | × Cross | Optional computer for the browser games |
| 4 | □ Square | Spare |

If the PS5 uses a different slot, use that slot. To recover the console connection, turn on the PS5, use a USB cable that carries data to connect its controller and press PS. [Sony’s slot and pairing instructions](https://www.playstation.com/en-gb/support/hardware/pair-dualsense-controller-bluetooth/)

## Play

| Control | Amazing Sniffio Sisters | sniffInvaders | Rotunda’s Rush |
| --- | --- | --- | --- |
| D-pad / left stick | Run and navigate | Steer and navigate | Move cursor |
| × Cross | Select or jump. Hold to jump higher. | Start, select or fire | Select two neighbours |
| ○ Circle | Back or pause | Back or pause | Cancel or open the TV menu |
| □ Square | Switch sisters | Toggle graphics | Hint |
| △ Triangle | Toggle graphics | Toggle sound | Toggle sound |
| Options | Pause or resume | Pause or resume | TV game menu or browser settings |
| Extra controls | D-pad Up also jumps | R1 or R2 fires | Right stick swaps. L1 powers, R1 scores, Create help. |

In **sniffInvaders**, starting on TV with Cross selects manual fire. Starting with remote OK selects auto-fire. While paused, use Left or Right to switch and Cross or OK to resume. On TV, L1 opens scores at the title, after game over or while paused.

In **Rotunda’s Rush**, centre the right stick after each flick. A swap starts from the current cursor. The TV remote still works for the whole game. On the web, Circle cancels a selection or closes a panel.

## If something feels wrong

- **PS5 connected instead.** Use the correct slot combination and press the face button before PS. Check the controller firmware before assigning another slot.
- **TV recognises the pad, game does not.** Check movement in TV settings and then in Controller check. Test one controller at a time. If the buttons look wrong, record which physical button gave which action and check the TV’s software update. A compatible USB data cable is another connection option on supported devices.
- **Lost connection.** Sniffio Sisters and sniffInvaders pause when their active controller disconnects. Reconnect, centre the sticks and press Options to resume. Rotunda’s Rush stops cursor repeat and keeps your board.
- **Playing in a browser.** Connect the pad to the device running the browser. Open the HTTPS game directly, focus the page and tap a direction. Some browsers expose a controller only after input. The games use the browser’s standard mapping. Try a current browser if the pad is unavailable. Click once if the browser blocks audio. [Browser Gamepad API](https://developer.mozilla.org/en-US/docs/Web/API/Gamepad_API/Using_the_Gamepad_API)

## Privacy and reuse

The TV manages Bluetooth. The games handle controller events locally while open. Pairing needs no additional game account, remote-control app, network relay, accessibility service or debugging connection. Existing online score features in the shooter and puzzle game remain separate. Remove an unwanted pairing in the TV’s accessories menu. You can turn off USB/network debugging after sideloading if you do not need it for development. Playing with the controller does not depend on debugging.

For a new game, see [Reusing the controller code](GAMEPAD-KIT.md).
