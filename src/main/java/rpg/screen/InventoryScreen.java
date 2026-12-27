package rpg.screen;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

import rpg.item.Inventory;
import rpg.item.Item;
import rpg.screen.Controls.Action;
import rpg.view.Images;
import rpg.view.Text;
import rpg.world.Player;
import rpg.world.World;

/** What the player owns, and the values of the figure. */
final class InventoryScreen extends Screen {
    private static final int COLUMNS = 4;
    private static final int SLOTS = 12;
    private static final int SLOT = 30;
    private final World world;
    private int selected;

    InventoryScreen(Game game, World world) {
        super(game);
        this.world = world;
    }

    private Inventory inventory() {
        return world.player().inventory;
    }

    private List<Map.Entry<Item, Integer>> items() {
        return List.copyOf(inventory().items().entrySet());
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels() || controls.isPressed(Action.INVENTORY)) {
            game.close();
            return;
        }
        int before = selected;
        if (controls.isPressed(Action.LEFT)) selected--;
        if (controls.isPressed(Action.RIGHT)) selected++;
        if (controls.isPressed(Action.UP)) selected -= COLUMNS;
        if (controls.isPressed(Action.DOWN)) selected += COLUMNS;
        selected = Math.floorMod(selected, SLOTS);
        if (selected != before) game.audio.play("move");
        if (controls.confirms() && selected < items().size()) use(items().get(selected).getKey());
    }

    private void use(Item item) {
        switch (item.kind) {
            case WEAPON, SHIELD -> {
                inventory().equip(item);
                game.audio.play("accept");
            }
            case FOOD -> world.player().drinkPotion(world);
            default -> game.audio.play("cancel");
        }
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 130);
        Panel.draw(g, 40, 24, 304, 168);
        Text.shadowed(g, "Inventory", 56, 36, Text.GOLD);
        List<Map.Entry<Item, Integer>> items = items();
        for (int i = 0; i < SLOTS; i++) {
            int x = 56 + i % COLUMNS * (SLOT + 3);
            int y = 52 + i / COLUMNS * (SLOT + 3);
            Panel.slot(g, x, y, SLOT, i == selected);
            if (i >= items.size()) continue;
            Item item = items.get(i).getKey();
            icon(g, item, x + SLOT / 2, y + SLOT / 2);
            if (items.get(i).getValue() > 1) Text.shadowed(g, String.valueOf(items.get(i).getValue()), x + SLOT - 9, y + SLOT - 10, Text.LIGHT);
            if (item == inventory().weapon() || item == inventory().shield()) Text.shadowed(g, "E", x + 3, y + 3, Text.GOLD);
        }
        if (selected < items.size()) {
            Item item = items.get(selected).getKey();
            Text.draw(g, item.title, 56, 158, Text.LIGHT);
            Text.draw(g, item.text, 56, 170, Text.MUTED);
        }
        status(g);
    }

    private void status(Graphics2D g) {
        Player player = world.player();
        int needed = Player.experienceFor(player.rank());
        String[][] values = {
            {"Rank", String.valueOf(player.rank())},
            {"Experience", needed == 0 ? "complete" : player.experience() + " / " + needed},
            {"Health", player.health() / 4.0 + " / " + player.maxHealth() / 4.0},
            {"Strength", String.valueOf(player.strength())},
            {"Gold", String.valueOf(inventory().gold())},
            {"Time", world.steps() / 3600 + " min"}};
        BufferedImage hero = Images.frame("actors/hero-idle", 0, (int) (System.nanoTime() / 250_000_000 % 4), 32, 32);
        g.drawImage(hero, 224, 30, 64, 64, null);
        for (int i = 0; i < values.length; i++) {
            Text.draw(g, values[i][0], 208, 94 + i * Text.LINE, Text.MUTED);
            Text.draw(g, values[i][1], 270, 94 + i * Text.LINE, Text.LIGHT);
        }
    }

    /** Draws an item around a centre, small ones twice as large. */
    static void icon(Graphics2D g, Item item, int x, int y) {
        BufferedImage image = item == Item.EMBER ? Images.frame("effects/fireball", 0, 0, 16, 16) : Images.get("items/" + item.id());
        int scale = image.getHeight() <= 12 ? 2 : 1;
        int width = image.getWidth() * scale;
        int height = image.getHeight() * scale;
        g.drawImage(image, x - width / 2, y - height / 2, width, height, null);
    }
}
