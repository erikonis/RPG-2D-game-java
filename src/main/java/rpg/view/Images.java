package rpg.view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import rpg.Resources;

/** Loads each picture once and cuts single frames out of it. */
public final class Images {
    private static final Map<String, BufferedImage> FILES = new HashMap<>();
    private static final Map<String, BufferedImage> FRAMES = new HashMap<>();
    private static final Map<BufferedImage, BufferedImage> WHITE = new HashMap<>();

    private Images() {
    }

    /** A picture by folder and name, for example "actors/slime". */
    public static BufferedImage get(String name) {
        return FILES.computeIfAbsent(name, key -> {
            try (InputStream stream = Resources.open("/" + key + ".png")) {
                BufferedImage file = ImageIO.read(stream);
                BufferedImage image = new BufferedImage(file.getWidth(), file.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = image.createGraphics();
                g.drawImage(file, 0, 0, null);
                g.dispose();
                return image;
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    /** One frame of a sheet with frames of equal size. */
    public static BufferedImage frame(String name, int column, int row, int width, int height) {
        return FRAMES.computeIfAbsent(name + ":" + column + "," + row + "," + width + "x" + height,
                key -> get(name).getSubimage(column * width, row * height, width, height));
    }

    /** An area given in cells of 16 pixels. */
    public static BufferedImage cells(String name, int column, int row, int width, int height) {
        return FRAMES.computeIfAbsent(name + "#" + column + "," + row + "," + width + "x" + height,
                key -> get(name).getSubimage(column * 16, row * 16, width * 16, height * 16));
    }

    /** The same shape in plain white, shown when something is hit. */
    public static BufferedImage white(BufferedImage image) {
        return WHITE.computeIfAbsent(image, key -> tinted(key, 0xFFFFFF));
    }

    static BufferedImage tinted(BufferedImage image, int rgb) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                result.setRGB(x, y, image.getRGB(x, y) & 0xFF000000 | rgb);
            }
        }
        return result;
    }
}
