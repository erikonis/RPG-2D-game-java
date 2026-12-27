package rpg.view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import rpg.Resources;

/** Writes with the pixel font of the game. Every letter takes only the width it needs. */
public final class Text {
    public static final int LINE = 10;
    public static final int DARK = 0x2B2430;
    public static final int LIGHT = 0xFFF6E8;
    public static final int GOLD = 0xFFC45A;
    public static final int MUTED = 0xA9A1B5;
    public static final int RED = 0xFF7A66;
    private static final int SIZE = 8;
    private static final int COLUMNS = 15;
    private static final int SPACE = 3;
    private static final Map<Integer, BufferedImage> SHEETS = new HashMap<>();
    private static final int[] LEFT = new int[127];
    private static final int[] WIDTH = new int[127];

    static {
        // Two rows of digits: where each letter begins in its cell, and how wide it is.
        List<String> sizes = Resources.lines("/ui/font.txt");
        for (char c = '!'; c < 127; c++) {
            LEFT[c] = sizes.get(0).charAt(c - '!') - '0';
            WIDTH[c] = sizes.get(1).charAt(c - '!') - '0';
        }
    }

    private Text() {
    }

    static int cellX(char c) {
        return (c - ' ') % COLUMNS * SIZE;
    }

    static int cellY(char c) {
        return (c - ' ') / COLUMNS * SIZE;
    }

    static int left(char c) {
        return LEFT[c];
    }

    public static int width(String text) {
        int width = 0;
        for (char c : text.toCharArray()) width += c == ' ' ? SPACE + 1 : WIDTH[c] + 1;
        return Math.max(0, width - 1);
    }

    public static void draw(Graphics2D g, String text, int x, int y, int rgb) {
        BufferedImage sheet = SHEETS.computeIfAbsent(rgb, key -> Images.tinted(Images.get("ui/font"), key));
        for (char c : text.toCharArray()) {
            if (c == ' ') {
                x += SPACE + 1;
                continue;
            }
            int from = cellX(c) + LEFT[c];
            g.drawImage(sheet, x, y, x + WIDTH[c], y + SIZE, from, cellY(c), from + WIDTH[c], cellY(c) + SIZE, null);
            x += WIDTH[c] + 1;
        }
    }

    /** With a dark shadow, to be readable on any ground. */
    public static void shadowed(Graphics2D g, String text, int x, int y, int rgb) {
        for (int[] side : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}}) draw(g, text, x + side[0], y + side[1], 0x141B1B);
        draw(g, text, x, y, rgb);
    }

    public static void centred(Graphics2D g, String text, int centre, int y, int rgb) {
        shadowed(g, text, centre - width(text) / 2, y, rgb);
    }

    /** Breaks a text into lines of a given width. */
    public static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (!line.isEmpty() && width(line + " " + word) > width) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}
