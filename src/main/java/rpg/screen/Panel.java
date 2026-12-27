package rpg.screen;

import java.awt.Color;
import java.awt.Graphics2D;

/** Frames and backgrounds shared by all menus. */
final class Panel {
    private Panel() {
    }

    static void draw(Graphics2D g, int x, int y, int width, int height) {
        frame(g, x, y, width, height, 0x141B1B);
        frame(g, x + 1, y + 1, width - 2, height - 2, 0x934F3C);
        frame(g, x + 2, y + 2, width - 4, height - 4, 0xFFAA5E);
        frame(g, x + 4, y + 4, width - 8, height - 8, 0x33293B);
    }

    private static void frame(Graphics2D g, int x, int y, int width, int height, int rgb) {
        g.setColor(new Color(rgb));
        g.fillRect(x + 1, y, width - 2, height);
        g.fillRect(x, y + 1, width, height - 2);
    }

    static void slot(Graphics2D g, int x, int y, int size, boolean selected) {
        g.setColor(new Color(selected ? 0xFFC45A : 0x5A4A66));
        g.fillRect(x, y, size, size);
        g.setColor(new Color(0x221B29));
        g.fillRect(x + 1, y + 1, size - 2, size - 2);
    }

    static void dim(Graphics2D g, int alpha) {
        g.setColor(new Color(16, 12, 24, alpha));
        g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
    }
}
