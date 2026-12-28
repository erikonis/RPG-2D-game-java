package rpg.browser;

import java.util.EnumSet;
import java.util.Set;

import org.teavm.jso.JSBody;
import org.teavm.jso.gamepad.Gamepad;
import org.teavm.jso.gamepad.GamepadButton;

import rpg.screen.Controls;
import rpg.screen.Controls.Action;

/** A gamepad. Browsers report no events for its buttons, so it is read before every picture. */
final class Pad {
    /** The buttons in the order that all browsers use for gamepads with the usual layout. */
    private static final Action[] BUTTONS = {
        Action.USE, Action.ROLL, Action.ATTACK, Action.DRINK, // below, right, left, above
        Action.INVENTORY, Action.MAP, null, null, // shoulders
        Action.MAP, Action.BACK, null, null, // select, start, sticks
        Action.UP, Action.DOWN, Action.LEFT, Action.RIGHT};
    private static final double DEAD = 0.4;

    private final Controls controls;
    private Set<Action> held = EnumSet.noneOf(Action.class);

    Pad(Controls controls) {
        this.controls = controls;
    }

    /** Passes on what has changed. Actions that are held by a key only stay as they are. */
    void read() {
        Set<Action> now = EnumSet.noneOf(Action.class);
        for (Gamepad pad : connected()) {
            GamepadButton[] buttons = pad.getButtons();
            for (int i = 0; i < Math.min(BUTTONS.length, buttons.length); i++) {
                if (BUTTONS[i] != null && buttons[i].isPressed()) now.add(BUTTONS[i]);
            }
            double[] axes = pad.getAxes();
            if (axes.length < 2) continue;
            if (axes[0] < -DEAD) now.add(Action.LEFT);
            if (axes[0] > DEAD) now.add(Action.RIGHT);
            if (axes[1] < -DEAD) now.add(Action.UP);
            if (axes[1] > DEAD) now.add(Action.DOWN);
        }
        for (Action action : now) if (!held.contains(action)) controls.press(action);
        for (Action action : held) if (!now.contains(action)) controls.release(action);
        held = now;
    }

    /** Empty also where the page around the game does not allow gamepads. */
    @JSBody(script = "try { return Array.from(navigator.getGamepads()).filter(pad => pad && pad.mapping === 'standard'); } catch (e) { return []; }")
    private static native Gamepad[] connected();
}
