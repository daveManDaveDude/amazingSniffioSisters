# Controller input for the next game

These are the three source files used by Amazing Sniffio Sisters, sniffInvaders and Rotunda’s Rush. No app service, native library or additional Android permission is needed. See [the room setup](CONTROLLERS.md) before testing on a TV.

| Source | Purpose |
| --- | --- |
| [PadState.java](android/src/PadState.java) | Digital controls, separate D-pad and stick axes, trigger thresholds |
| [Gamepad.java](android/src/Gamepad.java) | Android key, motion and disconnect callbacks |
| [gamepad.js](site/dist/gamepad.js) | Standard browser gamepads, any slot, with focus and disconnect handling |

Both platforms expose the previous and current state as bit masks. Each bit describes a physical position. Names use DualSense labels. Standard A/B/X/Y correspond to Cross/Circle/Square/Triangle respectively. Interpret them as actions in the game. Use `now & ~before` for a single press and `now & CROSS` for held input. Keep the latest held state for your next game tick. Never require a network round trip for input.

## Android TV 12 and newer

Copy both Java files into your source set under `uk/co/davemandave/controls/`, or include both in your existing javac source list. Use this as a base activity or copy the overrides into your own activity. Keep any remote handling after the gamepad check. Call the listener from the UI thread.

```java
import android.app.Activity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import uk.co.davemandave.controls.Gamepad;
import static uk.co.davemandave.controls.PadState.*;

public abstract class ControllerActivity extends Activity implements Gamepad.Listener {
    private Gamepad controller;
    protected int horizontal;
    protected boolean holdingJump;
    protected abstract void jumpPressed();
    protected abstract void togglePause();
    protected abstract void pauseIfPlaying();

    @Override protected void onResume() {
        super.onResume();
        if (controller == null) controller = new Gamepad(this, this);
        controller.start();
    }
    @Override protected void onPause() {
        controller.stop();
        padLost();
        super.onPause();
    }
    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused && controller != null) {
            controller.reset();
            padLost();
        }
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        return (controller != null && controller.key(e)) || super.dispatchKeyEvent(e);
    }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent e) {
        return (controller != null && controller.motion(e)) || super.dispatchGenericMotionEvent(e);
    }
    @Override public void padChanged(int before, int now) {
        int fresh = now & ~before;
        if ((fresh & OPTIONS) != 0) {
            horizontal = 0;
            holdingJump = false;
            togglePause();
            return;
        }
        int dir = directions(now, false);
        horizontal = ((dir & RIGHT) != 0 ? 1 : 0) - ((dir & LEFT) != 0 ? 1 : 0);
        holdingJump = (now & CROSS) != 0;
        if ((fresh & CROSS) != 0) jumpPressed();
    }
    @Override public void padLost() {
        horizontal = 0;
        holdingJump = false;
        pauseIfPlaying();
    }
}
```

Declare `android.hardware.gamepad` with `android:required="false"` if the remote works too. Handle `keyboard|keyboardHidden|navigation` configuration changes in the game activity and keep the normal Android Back path. For an Android WebView, forward fixed game actions through one input path and skip the browser poller inside the wrapper. Rotunda’s Rush does this. [Android input guide](https://developer.android.com/games/sdk/game-controller/controller-input) · [TV lifecycle](https://developer.android.com/training/tv/get-started/controllers)

## Browser

Serve over HTTPS or localhost. Load the classic script before your entry point. Adjust its relative path to match your distribution. This example shows the current input without a server or controller name lookup.

```html
<output id="controls">Press a controller button</output>
<script src="./site/dist/gamepad.js"></script>
<script>
const P = GamepadInput
const output = document.querySelector('#controls')
const idle = () => { output.textContent = 'Press a controller button' }
const controller = new P((before, now) => {
  const direction = P.cardinal(P.directions(now))
  const label = direction === P.LEFT ? 'Left' : direction === P.RIGHT ? 'Right' :
    direction === P.UP ? 'Up' : direction === P.DOWN ? 'Down' : 'Centre'
  output.textContent = label + (now & P.CROSS ? ' + Jump' : '')
  if ((now & ~before) & P.OPTIONS) output.textContent = 'Pause'
}, idle)
window.addEventListener('blur', idle)
document.addEventListener('visibilitychange', () => { if (document.hidden) idle() })
function frame() {
  controller.poll()
  requestAnimationFrame(frame)
}
requestAnimationFrame(frame)
</script>
```

In your game, call `poll()` once per animation frame. On focus loss or disconnect, clear held actions and pause real-time play. Stop the loop and call `destroy()` when unmounting. Keep touch and keyboard options for browsers that block the [Gamepad API](https://developer.mozilla.org/en-US/docs/Web/API/Gamepad_API/Using_the_Gamepad_API) or supply a non-standard mapping.

## Input conventions

* `directions(now, false)` gives the D-pad or horizontal left stick. Use it for side-scrolling. `cardinal(directions(now, true))` gives one menu direction. Use the same functions on the GamepadInput class in JavaScript.
* For one right-stick swap per flick, act only when `rightStick(before) == 0` and `rightStick(now) != 0`. Centre the stick to rearm.
* The active pad has priority until its controls are released. These single-player adapters do not implement multiplayer.
* The enter threshold is 0.50 and the release threshold is 0.32. A stick near the boundary should produce one action. Android merges key and hat events and deduplicates simultaneous trigger-axis and button reports.
* Reserve PS, Home and volume for the operating system. Never expose arbitrary commands to a WebView or ask for a player's Bluetooth identifiers.

## Check a new game

Try a diagonal run plus Cross, a short jump, a long jump, holding a menu direction and swapping input devices. Disconnect while moving, reconnect, then explicitly resume. Check that a sleeping controller and a second idle pad cannot start the game. Test the same sequence with only the remote. The Sniffio Sisters repository contains the complete example and tests.
