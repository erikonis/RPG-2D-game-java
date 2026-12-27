package rpg.world;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import rpg.Resources;
import rpg.story.Conversation;
import rpg.story.Story;

/** Checks the map and story files against each other. A mistake there would only be noticed late in the game. */
class MapsTest {
    private static final List<String> LEVELS = List.of("village", "elder-house", "shop", "grandmother-house", "forest", "cave", "crypt");

    private static Level read(String id) {
        return MapReader.read(id, new World(1));
    }

    /** All cells that can be reached from a place if every gate is open. */
    private static Set<Integer> reachable(Level level, int column, int row) {
        Set<Integer> seen = new HashSet<>();
        Deque<int[]> open = new ArrayDeque<>();
        open.add(new int[] {column, row});
        while (!open.isEmpty()) {
            int[] cell = open.poll();
            boolean gate = level.entities.stream().anyMatch(e -> e instanceof Gate && Level.cell(e.x) == cell[0] && Level.cell(e.y) == cell[1]);
            if (level.isBlocked(cell[0], cell[1]) || level.isOccupied(cell[0], cell[1]) && !gate) continue;
            if (!seen.add(cell[1] * level.columns + cell[0])) continue;
            for (Direction side : Direction.values()) open.add(new int[] {cell[0] + side.dx, cell[1] + side.dy});
        }
        return seen;
    }

    @ParameterizedTest
    @ValueSource(strings = {"village", "elder-house", "shop", "grandmother-house", "forest", "cave", "crypt"})
    void everythingCanBeReachedFromEveryEntrance(String id) {
        Level level = read(id);
        for (var spawn : level.spawns().entrySet()) {
            Set<Integer> cells = reachable(level, Level.cell(spawn.getValue().x()), Level.cell(spawn.getValue().y()));
            for (Entity entity : level.entities()) {
                int column = Level.cell(entity.x);
                int row = Level.cell(entity.y);
                boolean beside = cells.contains(row * level.columns + column);
                for (Direction side : Direction.values()) beside |= cells.contains((row + side.dy) * level.columns + column + side.dx);
                assertTrue(beside, entity.getClass().getSimpleName() + " at " + column + "," + row + " from " + spawn.getKey());
            }
            for (Portal portal : level.portals()) {
                int cell = Level.cell(portal.box().y() + 4) * level.columns + Level.cell(portal.box().x() + 4);
                assertTrue(cells.contains(cell), "Way to " + portal.level() + " from " + spawn.getKey());
            }
        }
    }

    @Test
    void everyWayLeadsToAnExistingPlaceBesideWhichNoWayBegins() {
        for (String id : LEVELS) {
            for (Portal portal : read(id).portals()) {
                Level target = read(portal.level());
                Spawn spawn = target.spawn(portal.spawn());
                Box player = Box.around(spawn.x(), spawn.y(), 10, 8);
                assertTrue(target.isFree(player, new Player(spawn.x(), spawn.y())), id + " to " + portal.level() + " ends in an obstacle");
            }
        }
    }

    @Test
    void everybodyHasSomethingToSay() {
        Story story = new Story();
        World world = new World(1);
        for (String id : LEVELS) {
            for (Entity entity : read(id).entities()) {
                if (entity instanceof Person person) assertNotNull(story.conversation(person.id, world));
            }
        }
    }

    /** A flag that is asked for but never set would block the story. */
    @Test
    void everyConditionCanBecomeTrue() {
        Set<String> possible = new HashSet<>();
        Set<String> asked = new HashSet<>();
        Story story = new Story();
        for (List<Conversation> person : story.conversations().values()) {
            for (Conversation conversation : person) {
                collect(conversation.condition().toString(), asked);
                for (String effect : conversation.effects()) if (effect.startsWith("flag ")) possible.add(effect.substring(5));
            }
        }
        story.goals().forEach(goal -> collect(goal.done().toString(), asked));
        for (String id : LEVELS) {
            Pattern condition = Pattern.compile(" if (.+)$");
            for (String line : Resources.lines("/maps/" + id + ".txt")) {
                Matcher matcher = condition.matcher(line);
                if (matcher.find()) collect(matcher.group(1), asked);
                Matcher boss = Pattern.compile("^. boss \\S+ (\\S+)").matcher(line);
                if (boss.find()) possible.add(boss.group(1));
            }
            for (Entity entity : read(id).entities()) {
                String place = id + ":" + Level.cell(entity.x) + "," + Level.cell(entity.y);
                if (entity instanceof Gate) possible.add("gate:" + place);
                if (entity instanceof Chest) possible.add("chest:" + place);
            }
        }
        asked.removeAll(possible);
        assertTrue(asked.isEmpty(), "Never set: " + asked);
    }

    private static void collect(String condition, Set<String> flags) {
        for (String term : condition.split("\\s+and\\s+")) {
            String name = term.replaceFirst("^not ", "").strip();
            if (!name.isEmpty() && !name.startsWith("has:")) flags.add(name);
        }
    }
}
