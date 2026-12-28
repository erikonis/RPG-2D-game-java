package rpg.screen;

import java.util.EnumSet;
import java.util.Set;

/** The state of the keys, translated into actions. Keys arrive from the window while the game reads them. */
public final class Controls {
    public enum Action { UP, DOWN, LEFT, RIGHT, ATTACK, USE, ROLL, DRINK, INVENTORY, MAP, BACK }

    private final Set<Action> held = EnumSet.noneOf(Action.class);
    private final Set<Action> fresh = EnumSet.noneOf(Action.class);
    private Set<Action> pressed = EnumSet.noneOf(Action.class);
    private boolean touch;

    /** Whether the player uses the buttons on a touch screen, whose labels differ from the keys. */
    public void setTouch(boolean touch) {
        this.touch = touch;
    }

    boolean isTouch() {
        return touch;
    }

    /** What the player has to press to use, talk or choose. */
    String useKey() {
        return touch ? "Use" : "E";
    }

    /** What the player has to press to leave a screen. */
    String backKey() {
        return touch ? "Menu" : "Esc";
    }

    public synchronized void press(Action action) {
        // A key that stays down sends the same message again and again. Only the first one counts.
        if (held.add(action)) fresh.add(action);
    }

    public synchronized void release(Action action) {
        held.remove(action);
    }

    public synchronized void releaseAll() {
        held.clear();
    }

    /** Begins a step: the keys pressed since the last one are new now. */
    public synchronized void next() {
        pressed = EnumSet.copyOf(fresh);
        fresh.clear();
    }

    public synchronized boolean isHeld(Action action) {
        // A very short press is not lost, even if the key is already up again.
        return held.contains(action) || pressed.contains(action);
    }

    public synchronized boolean isPressed(Action action) {
        return pressed.contains(action);
    }

    public boolean confirms() {
        return isPressed(Action.USE) || isPressed(Action.ATTACK);
    }

    public boolean cancels() {
        return isPressed(Action.BACK);
    }
}
