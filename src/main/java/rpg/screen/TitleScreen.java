package rpg.screen;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import rpg.screen.Menu.Entry;
import rpg.view.Text;
import rpg.view.WorldView;
import rpg.world.Intent;
import rpg.world.World;

/** The beginning: the title above a quiet view of the village. */
final class TitleScreen extends Screen {
    private final World scene = World.start(1);
    private final WorldView view = new WorldView(Game.WIDTH, Game.HEIGHT, false);
    private final Menu menu;
    private String note = "";
    private int time;

    TitleScreen(Game game) {
        super(game);
        List<Entry> entries = new ArrayList<>();
        if (game.saves.exists()) entries.add(Entry.of("Continue", () -> {
            if (!game.resume()) note = "The saved game cannot be read.";
        }));
        entries.add(Entry.of("New game", this::begin));
        entries.add(Entry.of("Settings", () -> game.open(new SettingsScreen(game))));
        if (!game.isInPage()) entries.add(Entry.of("Quit", game::quit));
        menu = new Menu(game, entries);
        scene.takeEvents();
        game.audio.music("title");
    }

    private void begin() {
        if (!game.saves.exists()) {
            game.startNew();
            return;
        }
        game.open(new QuestionScreen(game, "The saved game will be replaced. Begin a new one?", game::startNew));
    }

    @Override
    void update(Controls controls) {
        time++;
        scene.update(Intent.NONE);
        scene.takeEvents();
        view.update(scene);
        menu.update(controls);
    }

    @Override
    void draw(Graphics2D g) {
        view.draw(g, scene);
        Panel.dim(g, 110);
        var before = g.getTransform();
        g.translate(Game.WIDTH / 2.0, 46 + Math.round(Math.sin(time * 0.03) * 2));
        g.scale(3, 3);
        Text.centred(g, "The Lost Lantern", 0, -4, Text.GOLD);
        g.setTransform(before);
        Text.centred(g, "A small adventure in plain Java", Game.WIDTH / 2, 70, Text.LIGHT);
        menu.draw(g, Game.WIDTH / 2, 108);
        Text.centred(g, note, Game.WIDTH / 2, 176, Text.RED);
        String keys = game.controls.isTouch() ? "Arrows: move    Use: choose, talk, open" : "Arrows or WASD: move    E: use    Space: attack";
        Text.centred(g, keys, Game.WIDTH / 2, 200, Text.MUTED);
    }
}
