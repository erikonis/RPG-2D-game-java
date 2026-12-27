package rpg.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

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
        return FILES.computeIfAbsent(name, key -> Resources.image("/" + key + ".png"));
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

    /** The same shape in one colour. */
    static BufferedImage tinted(BufferedImage image, int rgb) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(image, 0, 0, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(new Color(rgb));
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.dispose();
        return result;
    }
}
