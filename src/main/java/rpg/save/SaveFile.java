package rpg.save;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import rpg.item.Inventory;
import rpg.item.Item;
import rpg.world.Player;
import rpg.world.World;

/**
 * Saves a game as a readable text file. Only what cannot be derived is stored: the levels follow from the map
 * files and from what the story remembers.
 */
public final class SaveFile {
    private static final String VERSION = "1";
    private final Path file;

    public SaveFile(Path file) {
        this.file = file;
    }

    public boolean exists() {
        return Files.isRegularFile(file);
    }

    public void save(World world) throws IOException {
        Player player = world.player();
        Inventory inventory = player.inventory;
        Properties data = new Properties();
        data.setProperty("version", VERSION);
        data.setProperty("level", world.level().id);
        data.setProperty("x", String.valueOf(player.x));
        data.setProperty("y", String.valueOf(player.y));
        data.setProperty("health", String.valueOf(player.health()));
        data.setProperty("extra-health", String.valueOf(player.extraHealth()));
        data.setProperty("experience", String.valueOf(player.experience()));
        data.setProperty("rank", String.valueOf(player.rank()));
        data.setProperty("gold", String.valueOf(inventory.gold()));
        data.setProperty("steps", String.valueOf(world.steps()));
        data.setProperty("weapon", inventory.weapon() == null ? "" : inventory.weapon().id());
        data.setProperty("shield", inventory.shield() == null ? "" : inventory.shield().id());
        for (Map.Entry<Item, Integer> entry : inventory.items().entrySet()) {
            data.setProperty("item." + entry.getKey().id(), entry.getValue().toString());
        }
        data.setProperty("flags", String.join(" ", world.flags()));

        // Written beside the old file and moved over it, so a crash cannot leave half a file.
        Files.createDirectories(file.getParent());
        Path fresh = file.resolveSibling(file.getFileName() + ".new");
        try (Writer writer = Files.newBufferedWriter(fresh, StandardCharsets.UTF_8)) {
            data.store(writer, "The Lost Lantern");
        }
        try {
            Files.move(fresh, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** The saved game, or nothing if there is none or if the file is damaged. */
    public Optional<World> load(long seed) {
        if (!exists()) return Optional.empty();
        Properties data = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            data.load(reader);
            return Optional.of(restore(data, seed));
        } catch (IOException | RuntimeException e) {
            System.err.println("The saved game cannot be read: " + e.getMessage());
            return Optional.empty();
        }
    }

    private static World restore(Properties data, long seed) {
        if (!VERSION.equals(data.getProperty("version"))) throw new IllegalArgumentException("unknown version");
        World world = new World(seed);
        // The flags come first, because they decide what is in the level.
        for (String flag : data.getProperty("flags").split(" ")) if (!flag.isEmpty()) world.setFlag(flag);
        world.enterAt(data.getProperty("level"), Double.parseDouble(data.getProperty("x")), Double.parseDouble(data.getProperty("y")));
        world.setSteps(Long.parseLong(data.getProperty("steps")));

        Player player = world.player();
        player.restore(number(data, "health"), number(data, "experience"), number(data, "rank"), number(data, "extra-health"));
        Inventory inventory = player.inventory;
        inventory.earn(number(data, "gold"));
        for (String key : data.stringPropertyNames()) {
            if (key.startsWith("item.")) inventory.add(Item.of(key.substring(5)), number(data, key));
        }
        equip(inventory, data.getProperty("weapon"), inventory.weapon());
        equip(inventory, data.getProperty("shield"), inventory.shield());
        return world;
    }

    private static void equip(Inventory inventory, String saved, Item present) {
        Item wanted = saved.isEmpty() ? null : Item.of(saved);
        if (wanted != present) inventory.equip(wanted == null ? present : wanted);
    }

    private static int number(Properties data, String key) {
        return Integer.parseInt(data.getProperty(key));
    }
}
