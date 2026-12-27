package rpg.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import rpg.Resources;
import rpg.item.Item;
import rpg.story.Condition;

/**
 * Reads a level from a text file. The file has three parts: the title, theme and music, then the map as it is seen
 * from above with one character per cell, and finally the meaning of every character that is not ground.
 */
final class MapReader {
    /** Size of a prop in cells, and the number of rows that block the way. */
    private record Shape(int width, int height, int solidRows) {
    }

    private static final Map<String, Shape> SHAPES = shapes();
    private static final char TREE = 'T';

    private final String id;
    private final World world;
    private final Map<String, String> head = new HashMap<>();
    private final List<String> rows = new ArrayList<>();
    private final Map<Character, String> legend = new HashMap<>();

    private MapReader(String id, World world) {
        this.id = id;
        this.world = world;
        List<String> lines = Resources.lines("/maps/" + id + ".txt");
        int start = lines.indexOf("map");
        int end = lines.indexOf("end");
        for (String line : lines.subList(0, start)) {
            if (line.isBlank()) continue;
            String[] parts = line.split(" ", 2);
            head.put(parts[0], parts[1].strip());
        }
        rows.addAll(lines.subList(start + 1, end));
        for (String line : lines.subList(end + 1, lines.size())) {
            if (!line.isBlank()) legend.put(line.charAt(0), line.substring(1).strip());
        }
    }

    static Level read(String id, World world) {
        return new MapReader(id, world).level();
    }

    /** The shapes stand in the same file as the pictures of the props, so both always fit together. */
    private static Map<String, Shape> shapes() {
        Map<String, Shape> shapes = new HashMap<>();
        for (String line : Resources.lines("/tiles/props.txt")) {
            if (line.isBlank() || line.startsWith("//")) continue;
            String[] words = line.split("\\s+");
            Function<Integer, Integer> number = index -> Integer.parseInt(words[index]);
            shapes.put(words[0], new Shape(number.apply(4), number.apply(5), number.apply(6)));
        }
        return shapes;
    }

    private Level level() {
        int width = rows.get(0).length();
        Ground[][] ground = new Ground[rows.size()][width];
        for (int row = 0; row < rows.size(); row++) {
            if (rows.get(row).length() != width) {
                throw new IllegalArgumentException(id + ", row " + row + ": " + rows.get(row).length() + " cells instead of " + width);
            }
            for (int column = 0; column < width; column++) ground[row][column] = groundAt(column, row);
        }
        Level level = new Level(id, head.get("title"), head.get("theme"), head.get("music"), ground);
        placeTrees(level);
        for (int row = 0; row < level.rows; row++) {
            for (int column = 0; column < level.columns; column++) {
                char symbol = rows.get(row).charAt(column);
                if (symbol == TREE || Ground.of(symbol) != null) continue;
                String meaning = legend.get(symbol);
                if (meaning == null) throw new IllegalArgumentException(id + ": no meaning for '" + symbol + "'");
                place(level, meaning, column, row);
            }
        }
        level.settle();
        return level;
    }

    /** Below a thing the ground is the same as beside it. */
    private Ground groundAt(int column, int row) {
        for (int i = column; i >= 0; i--) {
            char symbol = rows.get(row).charAt(i);
            Ground ground = Ground.of(symbol);
            if (ground != null && (i == column || !ground.solid)) return ground;
            if (symbol == TREE) break;
        }
        return Ground.GRASS;
    }

    /** Areas of trees are filled with trees of two by two cells. Single cells that remain become bushes. */
    private void placeTrees(Level level) {
        boolean[][] done = new boolean[level.rows][level.columns];
        for (int row = 0; row < level.rows; row++) {
            for (int column = 0; column < level.columns; column++) {
                if (!isTree(level, done, column, row)) continue;
                boolean large = isTree(level, done, column + 1, row) && isTree(level, done, column, row + 1)
                        && isTree(level, done, column + 1, row + 1);
                int size = large ? 2 : 1;
                for (int r = row; r < row + size; r++) {
                    for (int c = column; c < column + size; c++) {
                        done[r][c] = true;
                        level.block(c, r);
                    }
                }
                level.props.add(new Prop(large ? "tree" : "bush", column, row, size, size, size));
            }
        }
    }

    private boolean isTree(Level level, boolean[][] done, int column, int row) {
        return level.contains(column, row) && !done[row][column] && rows.get(row).charAt(column) == TREE;
    }

    private void place(Level level, String meaning, int column, int row) {
        String[] parts = meaning.split("\\s+if\\s+", 2);
        if (parts.length == 2 && !new Condition(parts[1]).test(world)) return;
        // Several things can stand in the same cell, such as a statue and what is written on it.
        for (String thing : parts[0].split("\\s*\\+\\s*")) placeOne(level, thing.split("\\s+"), column, row);
    }

    private void placeOne(Level level, String[] words, int column, int row) {
        double x = Level.centre(column);
        double y = Level.centre(row);
        String flag = words[0] + ":" + id + ":" + column + "," + row;
        switch (words[0]) {
            case "nothing" -> { }
            case "person" -> level.entities.add(new Person(words[1], x, y, Direction.valueOf(words[2].toUpperCase()), true));
            case "read" -> level.entities.add(new Person(words[1], x, y, Direction.DOWN, false));
            case "enemy" -> level.entities.add(new Enemy(EnemyType.of(words[1]), x, y, null));
            case "boss" -> {
                if (!world.hasFlag(words[2])) level.entities.add(new Enemy(EnemyType.of(words[1]), x, y, words[2]));
            }
            case "chest" -> {
                Item item = words[1].equals("gold") ? null : Item.of(words[1]);
                int count = words.length > 2 ? Integer.parseInt(words[2]) : 1;
                level.entities.add(new Chest(x, y, flag, item, count, world.hasFlag(flag)));
            }
            case "gate" -> {
                if (!world.hasFlag(flag)) level.entities.add(new Gate(x, y, Item.of(words[1]), flag));
            }
            case "shrine" -> level.entities.add(new Shrine(x, y));
            case "spawn" -> level.spawns.put(words[1], new Spawn(x, y, Direction.valueOf(words[2].toUpperCase())));
            case "portal" -> {
                level.unblock(column, row);
                level.portals.add(new Portal(Box.around(x, y, Level.CELL - 4, Level.CELL - 4), words[1], words[2]));
            }
            case "prop" -> prop(level, words[1], column, row);
            default -> throw new IllegalArgumentException(id + ": unknown thing " + words[0]);
        }
    }

    /** The given cell is the lower left one of the prop, where it stands on the ground. */
    private void prop(Level level, String name, int column, int row) {
        Shape shape = SHAPES.get(name);
        if (shape == null) throw new IllegalArgumentException(id + ": unknown prop " + name);
        int top = row - shape.height + 1;
        level.props.add(new Prop(name, column, top, shape.width, shape.height, shape.solidRows));
        for (int r = row - shape.solidRows + 1; r <= row; r++) {
            for (int c = column; c < column + shape.width; c++) level.block(c, r);
        }
    }
}
