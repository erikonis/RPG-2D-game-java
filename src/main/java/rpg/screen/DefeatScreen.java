package rpg.screen;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import rpg.screen.Menu.Entry;
import rpg.view.Text;

/** Shown when the player has no health left. */
final class DefeatScreen extends Screen {
    private final Menu menu;
    private int time;

    DefeatScreen(Game game) {
        super(game);
        List<Entry> entries = new ArrayList<>();
        if (game.saves.exists()) entries.add(Entry.of("Try again", () -> {
            if (!game.resume()) game.showTitle();
        }));
        entries.add(Entry.of("Title", game::showTitle));
        menu = new Menu(game, entries);
        game.audio.play("game-over");
    }

    @Override
    void update(Controls controls) {
        // A short pause, so that a key from the fight does not choose anything.
        if (++time > 50) menu.update(controls);
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, Math.min(190, time * 4));
        if (time < 30) return;
        Text.centred(g, "Your light went out", Game.WIDTH / 2, 80, Text.RED);
        Text.centred(g, "The last statue or door remembers you.", Game.WIDTH / 2, 94, Text.MUTED);
        menu.draw(g, Game.WIDTH / 2, 122);
    }
}
