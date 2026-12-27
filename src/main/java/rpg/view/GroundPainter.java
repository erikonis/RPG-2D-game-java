package rpg.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import rpg.world.Ground;
import rpg.world.Level;

/** Paints the unmoving ground of a level into one picture, once when the level is entered. */
final class GroundPainter {
    private static final int CELL = Level.CELL;
    private static final Color VOID = new Color(0x141B1B);
    private final Level level;
    private final Graphics2D g;

    private GroundPainter(Level level, Graphics2D g) {
        this.level = level;
        this.g = g;
    }

    static BufferedImage paint(Level level) {
        BufferedImage image = new BufferedImage(level.columns * CELL, level.rows * CELL, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        new GroundPainter(level, g).paint();
        g.dispose();
        return image;
    }

    private void paint() {
        for (int row = 0; row < level.rows; row++) {
            for (int column = 0; column < level.columns; column++) {
                switch (level.theme) {
                    case "village", "forest" -> outdoors(column, row);
                    case "cave" -> cave(column, row);
                    case "house" -> room(column, row, 0, 6, 5, 0);
                    case "crypt" -> room(column, row, 11, 12, 0, 6);
                    default -> throw new IllegalArgumentException("Unknown theme " + level.theme);
                }
            }
        }
    }

    private void tile(String sheet, int fromColumn, int fromRow, int column, int row) {
        g.drawImage(Images.cells("tiles/" + sheet, fromColumn, fromRow, 1, 1), column * CELL, row * CELL, null);
    }

    /** A number that looks random but is always the same for a cell. */
    private static int noise(int column, int row) {
        int n = column * 374761393 + row * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return (n ^ n >>> 16) & 0x7FFFFFFF;
    }

    private boolean is(int column, int row, Ground... kinds) {
        Ground ground = level.ground(column, row);
        for (Ground kind : kinds) if (ground == kind) return true;
        return false;
    }

    private void area(String sheet, int blockColumn, int blockRow, int column, int row, Ground... kinds) {
        int[] picture = Edges.picture(column, row, (c, r) -> is(c, r, kinds));
        tile(sheet, blockColumn + picture[0], blockRow + picture[1], column, row);
    }

    private void outdoors(int column, int row) {
        int detail = noise(column, row) % 12;
        tile("floor", detail < 4 ? 1 + detail : 0, 12, column, row);
        // Water continues below a bridge, and a path continues onto it.
        if (is(column, row, Ground.WATER, Ground.BRIDGE)) area("water", 0, 6, column, row, Ground.WATER, Ground.BRIDGE);
        if (is(column, row, Ground.PATH)) area("floor", 0, 7, column, row, Ground.PATH, Ground.BRIDGE);
        if (is(column, row, Ground.BRIDGE)) {
            boolean above = is(column, row - 1, Ground.BRIDGE);
            boolean below = is(column, row + 1, Ground.BRIDGE);
            tile("water", 1, above ? below ? 13 : 14 : 12, column, row);
        }
    }

    private void cave(int column, int row) {
        if (is(column, row, Ground.WALL)) {
            rock(column, row);
            return;
        }
        int detail = noise(column, row) % 14;
        tile("floor", 11 + (detail < 4 ? 1 + detail : 0), 19, column, row);
        if (is(column, row, Ground.PATH)) area("floor", 11, 14, column, row, Ground.PATH);
        if (is(column, row, Ground.WATER)) area("water", 13, 6, column, row, Ground.WATER);
        // The rock above throws a shadow on the floor.
        if (is(column, row - 1, Ground.WALL)) {
            g.setColor(new Color(20, 27, 27, 90));
            g.fillRect(column * CELL, row * CELL, CELL, 5);
        }
    }

    /** Rock is dark from above. Where the floor begins below it, its front is visible. */
    private void rock(int column, int row) {
        int x = column * CELL;
        int y = row * CELL;
        g.setColor(VOID);
        g.fillRect(x, y, CELL, CELL);
        if (!is(column, row + 1, Ground.WALL) && row + 1 < level.rows) {
            boolean left = !is(column - 1, row, Ground.WALL) || is(column - 1, row + 1, Ground.WALL);
            boolean right = !is(column + 1, row, Ground.WALL) || is(column + 1, row + 1, Ground.WALL);
            tile("relief", left ? 4 : right ? 6 : 5, 2, column, row);
        }
        g.setColor(new Color(0x5F7059));
        if (!is(column, row - 1, Ground.WALL)) g.fillRect(x, y, CELL, 2);
        boolean front = !is(column, row + 1, Ground.WALL);
        if (!front && !is(column - 1, row, Ground.WALL)) g.fillRect(x, y, 2, CELL);
        if (!front && !is(column + 1, row, Ground.WALL)) g.fillRect(x + CELL - 2, y, 2, CELL);
    }

    /** A rectangular room, surrounded by walls whose pictures form a frame of five by five cells. */
    private void room(int column, int row, int floorColumn, int floorRow, int wallColumn, int wallRow) {
        int right = level.columns - 1;
        int bottom = level.rows - 1;
        if (row == bottom && !level.isBlocked(column, row)) {
            // The way out: the floor continues into the dark.
            tile("rooms", floorColumn + 1, floorRow + 1, column, row);
            for (int i = 0; i < CELL; i += 2) {
                g.setColor(new Color(20, 27, 27, 255 * i / CELL));
                g.fillRect(column * CELL, row * CELL + i, CELL, 2);
            }
        } else if (is(column, row, Ground.WALL)) {
            g.setColor(VOID);
            g.fillRect(column * CELL, row * CELL, CELL, CELL);
            tile("walls", wallColumn + frame(column, right), wallRow + frame(row, bottom), column, row);
        } else {
            tile("rooms", floorColumn + (column == 1 ? 0 : column == right - 1 ? 2 : 1),
                    floorRow + (row == 1 ? 0 : row == bottom - 1 ? 2 : 1), column, row);
        }
    }

    private static int frame(int position, int last) {
        if (position == 0) return 0;
        if (position == last) return 4;
        return position == 1 ? 1 : position == last - 1 ? 3 : 2;
    }
}
