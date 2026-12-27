package rpg.world;

/**
 * What the player wants to do in one step. The world knows nothing about keys or windows, only about intents,
 * so a test can play the game as well as a person.
 */
public record Intent(double dx, double dy, boolean attack, boolean interact, boolean roll, boolean drink) {
    public static final Intent NONE = new Intent(0, 0, false, false, false, false);

    public static Intent move(double dx, double dy) {
        return new Intent(dx, dy, false, false, false, false);
    }

    public static Intent use() {
        return new Intent(0, 0, false, true, false, false);
    }

    public static Intent strike() {
        return new Intent(0, 0, true, false, false, false);
    }
}
