package rpg.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import rpg.item.Item;

/**
 * The state of the game: the player, the present level and everything that has happened so far. It is advanced in
 * equal steps, 60 per second, and knows nothing about how it is shown.
 */
public final class World {
    public static final String FIRST_LEVEL = "village";
    public static final String FIRST_SPAWN = "start";
    private static final double ACTION_RANGE = 24;

    private final Random random;
    private final Player player = new Player(0, 0);
    /** Everything the story has to remember, such as "met-elder" or an opened chest. */
    private final Set<String> flags = new TreeSet<>();
    private final List<Event> events = new ArrayList<>();
    private Level level;
    private long steps;
    private boolean onPortal;

    public World(long seed) {
        random = new Random(seed);
    }

    /** A new game at the beginning of the story. */
    public static World start(long seed) {
        World world = new World(seed);
        world.enter(FIRST_LEVEL, FIRST_SPAWN);
        return world;
    }

    /** Enters a level at a named place. The level is read again, so ordinary enemies are back. */
    public void enter(String levelId, String spawnName) {
        level = MapReader.read(levelId, this);
        Spawn spawn = level.spawn(spawnName);
        player.facing = spawn.facing();
        arrive(spawn.x(), spawn.y());
    }

    /** Enters a level at any place, to continue a saved game. */
    public void enterAt(String levelId, double x, double y) {
        level = MapReader.read(levelId, this);
        arrive(x, y);
    }

    private void arrive(double x, double y) {
        player.x = x;
        player.y = y;
        // Whoever arrives on a portal has to step off before it works again.
        onPortal = true;
        emit(Event.Kind.LEVEL, level.title, x, y);
    }

    public void update(Intent intent) {
        steps++;
        if (player.isAlive()) {
            player.act(this, intent);
            if (intent.interact()) act();
        }
        for (Entity entity : level.entities()) if (!entity.isRemoved()) entity.update(this);
        level.settle();
        usePortals();
    }

    private void act() {
        Entity target = target();
        if (target != null) target.interact(this);
    }

    /** The nearest thing in front of the player with which something can be done, or null. */
    public Entity target() {
        Entity best = null;
        double bestDistance = ACTION_RANGE;
        for (Entity entity : level.entities()) {
            if (entity.isRemoved() || entity.hint(this) == null) continue;
            // Measured from a point in front of the player, so that the view direction decides.
            double distance = Math.hypot(entity.x - player.x - player.facing.dx * 9, entity.y - player.y - player.facing.dy * 9);
            if (distance < bestDistance) {
                best = entity;
                bestDistance = distance;
            }
        }
        return best;
    }

    private void usePortals() {
        for (Portal portal : level.portals()) {
            if (!portal.box().overlaps(player.box())) continue;
            if (onPortal || !player.isAlive()) return;
            onPortal = true;
            if (level.isSealed()) {
                message("The way is closed by fire!");
                return;
            }
            enter(portal.level(), portal.spawn());
            emit(Event.Kind.SAVE, "", player.x, player.y);
            return;
        }
        onPortal = false;
    }

    public void give(Item item, int count) {
        player.inventory.add(item, count);
        message("Received " + item.title + (count > 1 ? " x" + count : ""));
    }

    /** Lets somebody disappear, for example because they go home. */
    public void removePerson(String id) {
        for (Entity entity : level.entities()) {
            if (entity instanceof Person person && person.id.equals(id)) {
                person.remove();
                effect("smoke", person.x, person.y - 4);
            }
        }
    }

    public void setFlag(String flag) {
        flags.add(flag);
    }

    public boolean hasFlag(String flag) {
        return flags.contains(flag);
    }

    public Set<String> flags() {
        return Collections.unmodifiableSet(flags);
    }

    public void emit(Event.Kind kind, String text, double x, double y) {
        events.add(new Event(kind, text, x, y));
    }

    public void sound(String name) {
        emit(Event.Kind.SOUND, name, player.x, player.y);
    }

    public void message(String text) {
        emit(Event.Kind.MESSAGE, text, player.x, player.y);
    }

    public void effect(String name, double x, double y) {
        emit(Event.Kind.EFFECT, name, x, y);
    }

    /** Hands over the events since the last call. */
    public List<Event> takeEvents() {
        List<Event> taken = List.copyOf(events);
        events.clear();
        return taken;
    }

    public Level level() {
        return level;
    }

    public Player player() {
        return player;
    }

    Random random() {
        return random;
    }

    /** Time played, in steps. */
    public long steps() {
        return steps;
    }

    public void setSteps(long steps) {
        this.steps = steps;
    }
}
