package rpg.view;

import java.util.function.BiPredicate;

/**
 * Chooses the picture for a cell of a path or a lake, so that its border fits the neighbours. There are 47 different
 * cases: four sides, and each corner counts only if both sides beside it belong to the same area.
 */
final class Edges {
    private static final int NORTH = 1, EAST = 2, SOUTH = 4, WEST = 8;
    private static final int NORTH_EAST = 16, SOUTH_EAST = 32, SOUTH_WEST = 64, NORTH_WEST = 128;

    /** Neighbours that belong to the area, then column and row of the picture in its block of 11 by 5 cells. */
    private static final int[][] TABLE = {
        {0, 3, 3}, {1, 3, 2}, {2, 0, 3}, {3, 4, 3}, {4, 3, 0}, {5, 3, 1}, {6, 4, 0}, {7, 4, 4}, {8, 2, 3}, {9, 7, 3},
        {10, 1, 3}, {11, 8, 3}, {12, 7, 0}, {13, 7, 4}, {14, 8, 0}, {15, 8, 4}, {19, 0, 2}, {23, 4, 1}, {27, 6, 3},
        {31, 9, 3}, {38, 0, 0}, {39, 4, 2}, {46, 6, 0}, {47, 9, 2}, {55, 0, 1}, {63, 6, 4}, {76, 2, 0}, {77, 7, 2},
        {78, 5, 0}, {79, 10, 2}, {95, 9, 1}, {110, 1, 0}, {111, 8, 2}, {127, 6, 2}, {137, 2, 2}, {139, 5, 3},
        {141, 7, 1}, {143, 10, 3}, {155, 1, 2}, {159, 8, 1}, {175, 9, 0}, {191, 6, 1}, {205, 2, 1}, {207, 5, 4},
        {223, 5, 1}, {239, 5, 2}, {255, 1, 1}};
    private static final int[][] PICTURE = new int[256][];

    static {
        for (int[] entry : TABLE) PICTURE[entry[0]] = new int[] {entry[1], entry[2]};
    }

    private Edges() {
    }

    /** Column and row of the picture for a cell. The predicate tells whether a cell belongs to the area. */
    static int[] picture(int column, int row, BiPredicate<Integer, Integer> inside) {
        int sides = 0;
        if (inside.test(column, row - 1)) sides |= NORTH;
        if (inside.test(column + 1, row)) sides |= EAST;
        if (inside.test(column, row + 1)) sides |= SOUTH;
        if (inside.test(column - 1, row)) sides |= WEST;
        int mask = sides;
        if (has(sides, NORTH | EAST) && inside.test(column + 1, row - 1)) mask |= NORTH_EAST;
        if (has(sides, SOUTH | EAST) && inside.test(column + 1, row + 1)) mask |= SOUTH_EAST;
        if (has(sides, SOUTH | WEST) && inside.test(column - 1, row + 1)) mask |= SOUTH_WEST;
        if (has(sides, NORTH | WEST) && inside.test(column - 1, row - 1)) mask |= NORTH_WEST;
        return PICTURE[mask];
    }

    private static boolean has(int sides, int wanted) {
        return (sides & wanted) == wanted;
    }
}
