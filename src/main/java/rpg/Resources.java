package rpg;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.imageio.ImageIO;

/** Access to the files that are packed with the game. The version for the browser has its own class for this. */
public final class Resources {
    private Resources() {
    }

    public static InputStream open(String path) {
        InputStream stream = Resources.class.getResourceAsStream(path);
        if (stream == null) throw new IllegalArgumentException("Missing file: " + path);
        return stream;
    }

    public static List<String> lines(String path) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(open(path), StandardCharsets.UTF_8))) {
            return reader.lines().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static boolean has(String path) {
        return Resources.class.getResource(path) != null;
    }

    public static BufferedImage image(String path) {
        try (InputStream stream = open(path)) {
            BufferedImage file = ImageIO.read(stream);
            BufferedImage image = new BufferedImage(file.getWidth(), file.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.drawImage(file, 0, 0, null);
            g.dispose();
            return image;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
