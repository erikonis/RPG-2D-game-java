package rpg.world;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.PriorityQueue;

/** Finds a short way around obstacles with the A* algorithm on the cells of a level. */
public final class Pathfinder {
    private static final int[][] SIDES = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    private Pathfinder() {
    }

    private record Step(int cell, int estimate) {
    }

    /**
     * The cells from the one after the start to the goal, each as {column, row}. Empty if there is no way.
     *
     * @param limit number of cells that may be examined, so that an unreachable goal does not cost much time
     */
    public static Deque<int[]> find(Level level, int fromColumn, int fromRow, int toColumn, int toRow, int limit) {
        Deque<int[]> path = new ArrayDeque<>();
        if (level.isOccupied(toColumn, toRow) || !level.contains(fromColumn, fromRow)) return path;
        int columns = level.columns;
        int[] cost = new int[columns * level.rows];
        int[] previous = new int[cost.length];
        Arrays.fill(cost, Integer.MAX_VALUE);
        Arrays.fill(previous, -1);
        int start = fromRow * columns + fromColumn;
        int goal = toRow * columns + toColumn;
        PriorityQueue<Step> open = new PriorityQueue<>((a, b) -> Integer.compare(a.estimate, b.estimate));
        cost[start] = 0;
        open.add(new Step(start, 0));
        for (int examined = 0; !open.isEmpty() && examined < limit; examined++) {
            int cell = open.poll().cell;
            if (cell == goal) break;
            int column = cell % columns;
            int row = cell / columns;
            for (int[] side : SIDES) {
                int nextColumn = column + side[0];
                int nextRow = row + side[1];
                if (level.isBlocked(nextColumn, nextRow)) continue;
                int next = nextRow * columns + nextColumn;
                int newCost = cost[cell] + 1;
                if (newCost >= cost[next] || level.isOccupied(nextColumn, nextRow)) continue;
                cost[next] = newCost;
                previous[next] = cell;
                open.add(new Step(next, newCost + Math.abs(toColumn - nextColumn) + Math.abs(toRow - nextRow)));
            }
        }
        if (cost[goal] == Integer.MAX_VALUE) return path;
        for (int cell = goal; cell != start; cell = previous[cell]) path.addFirst(new int[] {cell % columns, cell / columns});
        return path;
    }
}
