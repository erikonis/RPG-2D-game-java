package rpg.save;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** The preferences of the player. Every change is stored at once. */
public final class Settings {
    public static final int LOUDEST = 10;
    private final Path file;
    private int sounds = 7;
    private int music = 5;
    private boolean fullScreen;

    public Settings(Path file) {
        this.file = file;
        if (!Files.isRegularFile(file)) return;
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties data = new Properties();
            data.load(reader);
            sounds = limited(Integer.parseInt(data.getProperty("sounds")));
            music = limited(Integer.parseInt(data.getProperty("music")));
            fullScreen = Boolean.parseBoolean(data.getProperty("full-screen"));
        } catch (IOException | RuntimeException e) {
            System.err.println("The settings cannot be read, the usual ones are used: " + e.getMessage());
        }
    }

    private static int limited(int volume) {
        return Math.max(0, Math.min(LOUDEST, volume));
    }

    private void store() {
        Properties data = new Properties();
        data.setProperty("sounds", String.valueOf(sounds));
        data.setProperty("music", String.valueOf(music));
        data.setProperty("full-screen", String.valueOf(fullScreen));
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                data.store(writer, "The Lost Lantern");
            }
        } catch (IOException e) {
            System.err.println("The settings could not be saved: " + e.getMessage());
        }
    }

    public int sounds() {
        return sounds;
    }

    public int music() {
        return music;
    }

    public boolean fullScreen() {
        return fullScreen;
    }

    public void changeSounds(int by) {
        sounds = limited(sounds + by);
        store();
    }

    public void changeMusic(int by) {
        music = limited(music + by);
        store();
    }

    public void toggleFullScreen() {
        fullScreen = !fullScreen;
        store();
    }
}
