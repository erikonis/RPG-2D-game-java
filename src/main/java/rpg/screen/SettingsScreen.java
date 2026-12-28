package rpg.screen;

import java.awt.Graphics2D;
import java.util.List;

import rpg.save.Settings;
import rpg.screen.Menu.Entry;
import rpg.view.Text;

/** Volume, full screen and an overview of the keys. */
final class SettingsScreen extends Screen {
    private static final String[][] KEYS = {
        {"Move", "WASD or arrows"}, {"Attack", "Space or J"}, {"Use, talk", "E or Enter"}, {"Roll", "Shift or K"},
        {"Potion", "Q"}, {"Inventory", "I or Tab"}, {"Map", "M"}, {"Pause", "Esc"}, {"Full screen", "F11"}};
    private final Menu menu;

    SettingsScreen(Game game) {
        super(game);
        Settings settings = game.settings;
        menu = new Menu(game, List.of(
                new Entry(() -> "Sounds: " + settings.sounds(), null, () -> sounds(-1), () -> sounds(1)),
                new Entry(() -> "Music: " + settings.music(), null, () -> music(-1), () -> music(1)),
                new Entry(() -> "Full screen: " + (settings.fullScreen() ? "on" : "off"), settings::toggleFullScreen,
                        settings::toggleFullScreen, settings::toggleFullScreen),
                Entry.of("Back", game::close)));
    }

    private void sounds(int by) {
        game.settings.changeSounds(by);
        game.audio.setVolume(game.settings.sounds(), game.settings.music());
    }

    private void music(int by) {
        game.settings.changeMusic(by);
        game.audio.setVolume(game.settings.sounds(), game.settings.music());
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels()) game.close();
        else menu.update(controls);
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 150);
        // The buttons on a touch screen carry their names, so that the list of the keys is not needed.
        boolean touch = game.controls.isTouch();
        Panel.draw(g, 72, 14, 240, touch ? 92 : 188);
        Text.centred(g, "Settings", Game.WIDTH / 2, 24, Text.GOLD);
        menu.draw(g, Game.WIDTH / 2, 42);
        if (touch) return;
        for (int i = 0; i < KEYS.length; i++) {
            Text.draw(g, KEYS[i][0], 104, 106 + i * Text.LINE, Text.MUTED);
            // In a page the tab key leads out of the game, as everywhere in a browser.
            String key = game.isInPage() && KEYS[i][1].equals("I or Tab") ? "I" : KEYS[i][1];
            Text.draw(g, key, 188, 106 + i * Text.LINE, Text.LIGHT);
        }
    }
}
