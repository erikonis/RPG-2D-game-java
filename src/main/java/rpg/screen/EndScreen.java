package rpg.screen;

import java.awt.Graphics2D;

import rpg.view.Text;
import rpg.world.World;

/** The end of the story. Afterwards the game can be continued. */
final class EndScreen extends Screen {
    private static final String[] LINES = {
        "The lantern burns again.", "", "Thank you for playing.", "", "",
        "Program and story", "Erikas Kadisa", "",
        "Graphics, music and sounds", "Ninja Adventure by Pixel-boy and AAA (CC0)"};
    private final World world;
    private int time;

    EndScreen(Game game, World world) {
        super(game);
        this.world = world;
        game.audio.music("ending");
    }

    @Override
    void update(Controls controls) {
        if (++time > 120 && (controls.confirms() || controls.cancels())) {
            game.close();
        }
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, Math.min(200, time * 2));
        for (int i = 0; i < LINES.length; i++) {
            if (time < 30 + i * 12) continue;
            Text.centred(g, LINES[i], Game.WIDTH / 2, 34 + i * 12, i == 0 || i == 5 || i == 8 ? Text.GOLD : Text.LIGHT);
        }
        long minutes = world.steps() / 3600;
        String end = "Time: " + minutes + " min    Rank: " + world.player().rank() + "    " + game.controls.useKey() + ": continue";
        if (time > 170) Text.centred(g, end, Game.WIDTH / 2, 190, Text.MUTED);
    }
}
