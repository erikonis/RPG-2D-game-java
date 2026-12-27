package rpg;

import java.util.Deque;

import rpg.item.Item;
import rpg.story.Story;
import rpg.world.Box;
import rpg.world.Direction;
import rpg.world.Enemy;
import rpg.world.Entity;
import rpg.world.Event;
import rpg.world.Intent;
import rpg.world.Level;
import rpg.world.Pathfinder;
import rpg.world.Player;
import rpg.world.Portal;
import rpg.world.Shot;
import rpg.world.World;

/**
 * Plays the game by itself with the same intents as a person. It finds its way, talks to people and fights
 * with simple rules. If it reaches the end, a person can do so as well.
 */
class Bot {
    private static final int PATIENCE = 60 * 120;
    final World world;
    private final Story story = new Story();
    boolean defeated;
    boolean won;
    int potionsUsed;

    Bot(World world) {
        this.world = world;
    }

    private Player player() {
        return world.player();
    }

    /** Carries out an intent for one step. */
    protected void step(Intent intent) {
        world.update(intent);
        react();
    }

    /** Listens to everybody until the end and notes how the game goes on. */
    private void react() {
        for (var events = world.takeEvents(); !events.isEmpty(); events = world.takeEvents()) {
            for (Event event : events) {
                switch (event.kind()) {
                    case CONVERSATION -> story.conversation(event.text(), world).finish(world);
                    case DEFEAT -> defeated = true;
                    case VICTORY -> won = true;
                    default -> { }
                }
            }
        }
    }

    /** Walks to a cell and fights on the way. Ends early after a defeat or a change of the level. */
    void walkTo(int column, int row) {
        Level level = world.level();
        for (int i = 0; i < PATIENCE && !defeated && level == world.level(); i++) {
            if (Level.cell(player().x) == column && Level.cell(player().y) == row
                    && Math.hypot(player().x - Level.centre(column), player().y - Level.centre(row)) < 3) return;
            Intent fight = fight(42);
            step(fight != null ? fight : towards(column, row));
        }
        if (!defeated && level == world.level()) {
            throw new AssertionError("No way in " + level.id + " to " + column + "," + row + ", stuck at "
                    + Level.cell(player().x) + "," + Level.cell(player().y));
        }
    }

    private Intent towards(int column, int row) {
        Deque<int[]> path = Pathfinder.find(world.level(), Level.cell(player().x), Level.cell(player().y), column, row, 100_000);
        int[] next = path.isEmpty() ? new int[] {column, row} : path.peek();
        // First to the middle of the present row or column, then on. This avoids getting caught at corners.
        double dx = Level.centre(next[0]) - player().x;
        double dy = Level.centre(next[1]) - player().y;
        return Intent.move(Math.abs(dx) < 1 ? 0 : dx, Math.abs(dy) < 1 ? 0 : dy);
    }

    /** What to do against enemies nearby, or null if there are none. */
    private Intent fight(double range) {
        Player player = player();
        if (player.health() <= 4 && player.inventory.has(Item.POTION)) {
            potionsUsed++;
            return new Intent(0, 0, false, false, false, true);
        }
        for (Entity entity : world.level().entities()) {
            if (entity instanceof Shot shot && shot.distanceTo(player) < 30 && player.rolling() == 0
                    && shot.box().grown(8).overlaps(player.box().moved(-shot.speedX * 8, -shot.speedY * 8))) {
                return new Intent(-shot.speedY, shot.speedX, false, false, true, false);
            }
        }
        Enemy nearest = nearest(range);
        if (nearest == null) return null;
        double dx = nearest.x - player.x;
        double dy = nearest.y - player.y;
        if (nearest.isWarning() && nearest.distanceTo(player) < 70) return new Intent(-dy, dx, false, false, true, false);
        Direction side = Direction.of(dx, dy, player.facing);
        Box reach = Box.around(player.x + side.dx * 14, player.y - 3 + side.dy * 13, 22, 22);
        if (reach.overlaps(nearest.body())) return new Intent(side.dx, side.dy, true, false, false, false);
        return towards(Level.cell(nearest.x), Level.cell(nearest.y));
    }

    private Enemy nearest(double range) {
        Enemy nearest = null;
        for (Entity entity : world.level().entities()) {
            if (entity instanceof Enemy enemy && enemy.isAlive() && enemy.distanceTo(player()) < range
                    && world.level().canSee(player().x, player().y, enemy.x, enemy.y)
                    && !world.level().isBlocked(Level.cell(enemy.x), Level.cell(enemy.y))
                    && (nearest == null || enemy.distanceTo(player()) < nearest.distanceTo(player()))) nearest = enemy;
        }
        return nearest;
    }

    void fightAll() {
        for (int i = 0; i < PATIENCE && !defeated && world.level().isSealed(); i++) {
            Intent fight = fight(1000);
            step(fight == null ? Intent.NONE : fight);
        }
        if (!defeated && world.level().isSealed()) throw new AssertionError("The fight does not end");
    }

    /** Goes beside a thing, looks at it and uses it. */
    void use(int column, int row) {
        for (Direction side : Direction.values()) {
            int besideColumn = column + side.dx;
            int besideRow = row + side.dy;
            if (world.level().isOccupied(besideColumn, besideRow)) continue;
            if (Pathfinder.find(world.level(), Level.cell(player().x), Level.cell(player().y), besideColumn, besideRow, 100_000).isEmpty()
                    && !(Level.cell(player().x) == besideColumn && Level.cell(player().y) == besideRow)) continue;
            walkTo(besideColumn, besideRow);
            if (defeated) return;
            player().facing = side.opposite();
            step(Intent.use());
            return;
        }
        throw new AssertionError("Cannot reach " + column + "," + row + " in " + world.level().id);
    }

    /** Walks through the way that leads to a level. */
    void leaveTo(String levelId) {
        for (Portal portal : world.level().portals()) {
            if (!portal.level().equals(levelId)) continue;
            walkTo(Level.cell(portal.box().x() + 4), Level.cell(portal.box().y() + 4));
            if (!defeated && !world.level().id.equals(levelId)) throw new AssertionError("Not arrived in " + levelId);
            return;
        }
        throw new AssertionError("No way from " + world.level().id + " to " + levelId);
    }
}
