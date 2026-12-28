package rpg.screen;

import java.awt.Graphics2D;
import java.util.List;

import rpg.item.Inventory;
import rpg.item.Item;
import rpg.screen.Controls.Action;
import rpg.view.Text;
import rpg.world.World;

/** Buying and selling things for gold. */
final class ShopScreen extends Screen {
    private static final int ROW = 28;
    private static final int VISIBLE = 4;
    private final World world;
    private final List<Item> goods;
    private boolean selling;
    private int selected;
    private String note = "";

    ShopScreen(Game game, World world, List<Item> goods) {
        super(game);
        this.world = world;
        this.goods = goods;
    }

    private Inventory inventory() {
        return world.player().inventory;
    }

    private List<Item> list() {
        return selling ? inventory().items().keySet().stream().filter(item -> item.worth > 0).toList() : goods;
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels()) {
            game.close();
            return;
        }
        if (controls.isPressed(Action.LEFT) || controls.isPressed(Action.RIGHT)) {
            selling = !selling;
            selected = 0;
            note = "";
            game.audio.play("move");
        }
        List<Item> list = list();
        if (list.isEmpty()) return;
        int before = selected;
        if (controls.isPressed(Action.UP)) selected--;
        if (controls.isPressed(Action.DOWN)) selected++;
        selected = Math.floorMod(selected, list.size());
        if (selected != before) {
            game.audio.play("move");
            note = "";
        }
        if (controls.confirms()) {
            if (selling) sell(list.get(selected));
            else buy(list.get(selected));
        }
    }

    private boolean isOwned(Item item) {
        return item.kind != Item.Kind.FOOD && inventory().has(item);
    }

    private void buy(Item item) {
        if (isOwned(item)) {
            answer("You already have one.", "cancel");
        } else if (inventory().pay(item.price)) {
            inventory().add(item, 1);
            answer("Thank you!", "coin");
        } else {
            answer("Not enough gold.", "cancel");
        }
    }

    private void sell(Item item) {
        if (inventory().sell(item)) {
            answer("I can use that.", "coin");
            selected = Math.max(0, Math.min(selected, list().size() - 1));
        } else {
            answer("Keep it. You will need a weapon.", "cancel");
        }
    }

    private void answer(String text, String sound) {
        note = text;
        game.audio.play(sound);
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 130);
        int height = 74 + VISIBLE * ROW;
        int top = (Game.HEIGHT - height) / 2;
        Panel.draw(g, 62, top, 260, height);
        Text.shadowed(g, "Buy", 78, top + 12, selling ? Text.MUTED : Text.GOLD);
        Text.shadowed(g, "Sell", 104, top + 12, selling ? Text.GOLD : Text.MUTED);
        String gold = inventory().gold() + " gold";
        Text.shadowed(g, gold, 306 - Text.width(gold), top + 12, Text.GOLD);
        List<Item> list = list();
        // A long list moves with the selection.
        int first = Math.max(0, selected - VISIBLE + 1);
        for (int i = first; i < Math.min(list.size(), first + VISIBLE); i++) {
            Item item = list.get(i);
            int y = top + 28 + (i - first) * ROW;
            Panel.slot(g, 78, y, 24, i == selected);
            InventoryScreen.icon(g, item, 90, y + 12);
            int count = inventory().count(item);
            Text.draw(g, item.title + (selling && count > 1 ? " x" + count : ""), 110, y + 3, i == selected ? Text.GOLD : Text.LIGHT);
            Text.draw(g, item.text, 110, y + 14, Text.MUTED);
            String price = selling ? String.valueOf(item.worth) : isOwned(item) ? "owned" : String.valueOf(item.price);
            Text.draw(g, price, 306 - Text.width(price), y + 3, Text.LIGHT);
        }
        if (list.isEmpty()) Text.draw(g, "You have nothing to sell.", 78, top + 34, Text.MUTED);
        Text.draw(g, note, 78, top + height - 34, Text.LIGHT);
        String keys = "Left, right: buy, sell    " + game.controls.useKey() + ": choose    " + game.controls.backKey() + ": leave";
        Text.draw(g, keys, 78, top + height - 20, Text.MUTED);
    }
}
