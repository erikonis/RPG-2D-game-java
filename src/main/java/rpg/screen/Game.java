package rpg.screen;

import java.awt.Graphics2D;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Optional;

import rpg.audio.Audio;
import rpg.save.SaveFile;
import rpg.save.Settings;
import rpg.save.TextFile;
import rpg.story.Story;
import rpg.world.World;

/**
 * Connects the parts of the game and holds the stack of screens. It is independent of the window: it reads
 * {@link Controls} and draws a picture of fixed size.
 */
public final class Game {
    public static final int WIDTH = 384;
    public static final int HEIGHT = 216;

    public final Controls controls = new Controls();
    final Audio audio;
    final Story story = new Story();
    final SaveFile saves;
    final Settings settings;
    private final Runnable quit;
    private final Deque<Screen> screens = new ArrayDeque<>();

    /**
     * @param folder where the saved game and the settings are kept
     * @param quit   what happens when the player leaves the game
     */
    public Game(Audio audio, Path folder, Runnable quit) {
        this(audio, new SaveFile(folder.resolve("saved-game.txt")), new Settings(folder.resolve("settings.txt")), quit);
    }

    /** The game as part of a page, which the player leaves without a menu. */
    public Game(Audio audio, TextFile savedGame, TextFile settings) {
        this(audio, new SaveFile(savedGame), new Settings(settings), null);
    }

    private Game(Audio audio, SaveFile saves, Settings settings, Runnable quit) {
        this.audio = audio;
        this.saves = saves;
        this.settings = settings;
        this.quit = quit;
        audio.setVolume(settings.sounds(), settings.music());
        showTitle();
    }

    /** One step, 60 times per second. */
    public void update() {
        controls.next();
        for (Screen screen : screens) screen.animate();
        screens.peek().update(controls);
    }

    public void draw(Graphics2D g) {
        for (Iterator<Screen> lowestFirst = screens.descendingIterator(); lowestFirst.hasNext(); ) lowestFirst.next().draw(g);
    }

    void open(Screen screen) {
        screens.push(screen);
    }

    void close() {
        screens.pop();
    }

    void showTitle() {
        screens.clear();
        open(new TitleScreen(this));
    }

    public void startNew() {
        startNew(System.nanoTime());
    }

    /** The same seed and the same keys always lead to the same game. */
    public void startNew(long seed) {
        play(World.start(seed));
    }

    /** Continues the saved game, if there is one that can be read. */
    public boolean resume() {
        Optional<World> saved = saves.load(System.nanoTime());
        saved.ifPresent(this::play);
        return saved.isPresent();
    }

    private void play(World world) {
        screens.clear();
        open(new PlayScreen(this, world));
    }

    boolean save(World world) {
        try {
            saves.save(world);
            return true;
        } catch (IOException e) {
            System.err.println("The game could not be saved: " + e.getMessage());
            return false;
        }
    }

    boolean isInPage() {
        return quit == null;
    }

    void quit() {
        quit.run();
    }

    public boolean isPlaying() {
        return screens.peek() instanceof PlayScreen;
    }

    /** The window lost the attention of the player. */
    public void pause() {
        if (screens.peek() instanceof PlayScreen play) play.pause();
    }

    /**
     * The window is about to close. The game is saved, except in moments that cannot be continued:
     * during a conversation, whose effects come at its end, after a defeat, and in front of a boss.
     */
    public void leave() {
        World world = world();
        boolean calm = isPlaying() || screens.peek() instanceof PauseScreen;
        if (world != null && calm && world.player().isAlive() && !world.level().isSealed()) save(world);
    }

    public boolean isFullScreen() {
        return settings.fullScreen();
    }

    public void toggleFullScreen() {
        settings.toggleFullScreen();
    }

    /** The world that is being played, or null in the title screen. */
    public World world() {
        return screens.peekLast() instanceof PlayScreen play ? play.world() : null;
    }

    /** The name of the uppermost screen, used by the tests. */
    public String screen() {
        return screens.peek().getClass().getSimpleName();
    }
}
