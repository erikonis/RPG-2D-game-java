package rpg.screen;

import java.awt.Graphics2D;
import java.util.List;

import rpg.screen.Menu.Entry;
import rpg.view.Text;
import rpg.world.World;

/** Stops the game and offers to save or leave. */
final class PauseScreen extends Screen {
    private final Menu menu;
    private String note = "";

    PauseScreen(Game game, World world) {
        super(game);
        menu = new Menu(game, List.of(
                Entry.of("Continue", game::close),
                Entry.of("Save", () -> note = game.save(world) ? "Saved." : "Saving failed."),
                Entry.of("Settings", () -> game.open(new SettingsScreen(game))),
                Entry.of("Save and leave", () -> {
                    if (game.save(world)) game.showTitle();
                    else note = "Saving failed.";
                })));
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels()) game.close();
        else menu.update(controls);
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 130);
        Panel.draw(g, 122, 48, 140, 116);
        Text.centred(g, "Pause", Game.WIDTH / 2, 60, Text.GOLD);
        menu.draw(g, Game.WIDTH / 2, 82);
        Text.centred(g, note, Game.WIDTH / 2, 146, Text.MUTED);
    }
}
