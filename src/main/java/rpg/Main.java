package rpg;

import java.nio.file.Path;

/** Starts the game. */
public final class Main {
    public static final String TITLE = "The Lost Lantern";

    private Main() {
    }

    public static void main(String[] arguments) {
        Path folder = Path.of(System.getProperty("user.home"), ".lost-lantern");
        new GameWindow(TITLE, folder).run();
        System.exit(0);
    }
}
