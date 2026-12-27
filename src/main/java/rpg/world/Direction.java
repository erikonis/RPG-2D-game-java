package rpg.world;

/** The four directions a figure can face. The order is that of the columns in the sprite sheets. */
public enum Direction {
    DOWN(0, 1), UP(0, -1), LEFT(-1, 0), RIGHT(1, 0);

    public final int dx;
    public final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** The direction closest to a movement, or {@code fallback} if there is no movement. */
    public static Direction of(double dx, double dy, Direction fallback) {
        if (dx == 0 && dy == 0) return fallback;
        if (Math.abs(dx) > Math.abs(dy)) return dx < 0 ? LEFT : RIGHT;
        return dy < 0 ? UP : DOWN;
    }

    public Direction opposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
