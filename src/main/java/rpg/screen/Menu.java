package rpg.screen;

import java.awt.Graphics2D;
import java.util.List;
import java.util.function.Supplier;

import rpg.screen.Controls.Action;
import rpg.view.Text;

/** A list of entries, one of which is selected. Entries can also be changed to the left and right. */
final class Menu {
    /** @param label is read again for every picture, so it can contain a changing value */
    record Entry(Supplier<String> label, Runnable choose, Runnable less, Runnable more) {
        static Entry of(String label, Runnable choose) {
            return new Entry(() -> label, choose, null, null);
        }
    }

    private static final int LINE = 14;
    private final Game game;
    private final List<Entry> entries;
    private int selected;

    Menu(Game game, List<Entry> entries) {
        this.game = game;
        this.entries = entries;
    }

    void update(Controls controls) {
        if (controls.isPressed(Action.UP)) move(-1);
        if (controls.isPressed(Action.DOWN)) move(1);
        Entry entry = entries.get(selected);
        if (controls.isPressed(Action.LEFT) && entry.less != null) change(entry.less);
        if (controls.isPressed(Action.RIGHT) && entry.more != null) change(entry.more);
        if (controls.confirms() && entry.choose != null) {
            game.audio.play("accept");
            entry.choose.run();
        }
    }

    private void move(int by) {
        selected = Math.floorMod(selected + by, entries.size());
        game.audio.play("move");
    }

    private void change(Runnable change) {
        change.run();
        game.audio.play("move");
    }

    int height() {
        return entries.size() * LINE;
    }

    void draw(Graphics2D g, int centre, int y) {
        for (int i = 0; i < entries.size(); i++) {
            String label = entries.get(i).label.get();
            Text.centred(g, label, centre, y + i * LINE, i == selected ? Text.GOLD : Text.LIGHT);
            if (i == selected) {
                int half = Text.width(label) / 2 + 10;
                Text.shadowed(g, ">", centre - half, y + i * LINE, Text.GOLD);
                Text.shadowed(g, "<", centre + half - 5, y + i * LINE, Text.GOLD);
            }
        }
    }
}
