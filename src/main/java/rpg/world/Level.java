package rpg.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** One map: its ground, the things on it and the entities that are in it at the moment. */
public final class Level {
    /** Length of the side of a cell in pixels. */
    public static final int CELL = 16;

    public final String id;
    public final String title;
    public final String theme;
    public final String music;
    public final int columns;
    public final int rows;
    private final Ground[][] ground;
    private final boolean[][] blocked;
    final List<Prop> props = new ArrayList<>();
    final List<Entity> entities = new ArrayList<>();
    final List<Portal> portals = new ArrayList<>();
    final Map<String, Spawn> spawns = new HashMap<>();
    private final List<Entity> arriving = new ArrayList<>();

    Level(String id, String title, String theme, String music, Ground[][] ground) {
        this.id = id;
        this.title = title;
        this.theme = theme;
        this.music = music;
        this.ground = ground;
        this.rows = ground.length;
        this.columns = ground[0].length;
        this.blocked = new boolean[rows][columns];
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) blocked[row][column] = ground[row][column].solid;
        }
    }

    void block(int column, int row) {
        if (contains(column, row)) blocked[row][column] = true;
    }

    void unblock(int column, int row) {
        if (contains(column, row)) blocked[row][column] = false;
    }

    public boolean contains(int column, int row) {
        return column >= 0 && row >= 0 && column < columns && row < rows;
    }

    /** The ground of a cell. Beyond the edge the last cell continues, so that borders look right. */
    public Ground ground(int column, int row) {
        return ground[Math.max(0, Math.min(rows - 1, row))][Math.max(0, Math.min(columns - 1, column))];
    }

    /** Whether the ground or an unmoving thing blocks a cell. Everything beyond the edge is blocked. */
    public boolean isBlocked(int column, int row) {
        return !contains(column, row) || blocked[row][column];
    }

    /** Whether a cell cannot be walked through, because of the ground or because somebody or something stands there. */
    public boolean isOccupied(int column, int row) {
        if (isBlocked(column, row)) return true;
        for (Entity entity : entities) {
            if (entity.solid() && !entity.isRemoved() && cell(entity.x) == column && cell(entity.y) == row) return true;
        }
        return false;
    }

    /** Whether an area is free for a creature. Creatures do not block each other. */
    public boolean isFree(Box area, Entity mover) {
        if (touchesBlocked(area)) return false;
        for (Entity entity : entities) {
            if (entity == mover || !entity.solid() || entity.isRemoved()) continue;
            // Somebody who already stands inside may walk out again.
            if (area.overlaps(entity.box()) && !mover.box().overlaps(entity.box())) return false;
        }
        return true;
    }

    /** Only the few cells below the area are looked at, so the size of the map does not matter. */
    public boolean touchesBlocked(Box area) {
        int left = cell(area.x());
        int right = cell(area.x() + area.width() - 0.001);
        int top = cell(area.y());
        int bottom = cell(area.y() + area.height() - 0.001);
        for (int row = top; row <= bottom; row++) {
            for (int column = left; column <= right; column++) if (isBlocked(column, row)) return true;
        }
        return false;
    }

    /** Like {@link #touchesBlocked}, but only for the ground, without the things on it. */
    boolean touchesWall(Box area) {
        for (int row = cell(area.y()); row <= cell(area.y() + area.height() - 0.001); row++) {
            for (int column = cell(area.x()); column <= cell(area.x() + area.width() - 0.001); column++) {
                if (!contains(column, row) || ground[row][column].solid) return true;
            }
        }
        return false;
    }

    /** Whether nothing unmoving stands between two points. */
    public boolean canSee(double fromX, double fromY, double toX, double toY) {
        int steps = (int) (Math.hypot(toX - fromX, toY - fromY) / 4) + 1;
        for (int i = 0; i <= steps; i++) {
            double x = fromX + (toX - fromX) * i / steps;
            double y = fromY + (toY - fromY) * i / steps;
            int column = cell(x);
            int row = cell(y);
            if (isBlocked(column, row) && ground(column, row) != Ground.WATER) return false;
        }
        return true;
    }

    public static int cell(double pixels) {
        return (int) Math.floor(pixels / CELL);
    }

    public static double centre(int cell) {
        return (cell + 0.5) * CELL;
    }

    /** Adds an entity after the present step, so that the list does not change while it is read. */
    public void add(Entity entity) {
        arriving.add(entity);
    }

    void settle() {
        entities.addAll(arriving);
        arriving.clear();
        entities.removeIf(Entity::isRemoved);
    }

    public List<Entity> entities() {
        return Collections.unmodifiableList(entities);
    }

    public List<Prop> props() {
        return Collections.unmodifiableList(props);
    }

    public List<Portal> portals() {
        return Collections.unmodifiableList(portals);
    }

    public Spawn spawn(String name) {
        Spawn spawn = spawns.get(name);
        if (spawn == null) throw new IllegalArgumentException("Level " + id + " has no place called " + name);
        return spawn;
    }

    public Map<String, Spawn> spawns() {
        return Collections.unmodifiableMap(spawns);
    }

    /** Ways out are closed as long as a boss is alive. */
    public boolean isSealed() {
        for (Entity entity : entities) if (entity instanceof Enemy enemy && enemy.type.boss && enemy.isAlive()) return true;
        return false;
    }
}
