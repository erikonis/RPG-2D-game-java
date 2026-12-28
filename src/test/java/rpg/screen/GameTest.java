package rpg.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import rpg.audio.Audio;
import rpg.item.Item;
import rpg.screen.Controls.Action;
import rpg.world.Event;

/** Uses the game with keys, like a player, and draws every screen once. */
class GameTest {
    @TempDir
    Path folder;
    private Game game;
    private boolean quit;

    @BeforeEach
    void open() {
        game = new Game(Audio.SILENT, folder, () -> quit = true);
    }

    private void press(Action... actions) {
        for (Action action : actions) {
            game.controls.press(action);
            game.update();
            game.controls.release(action);
            game.update();
            BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = picture.createGraphics();
            game.draw(g);
            g.dispose();
        }
    }

    @Test
    void theTitleLeadsIntoTheGameAndOut() {
        assertEquals("TitleScreen", game.screen());
        press(Action.UP, Action.USE);
        assertTrue(quit, "the last entry is Quit");
        press(Action.DOWN, Action.USE);
        assertTrue(game.isPlaying());
    }

    @Test
    void hintsNameWhatThePlayerCanPress() {
        assertEquals("E", game.controls.useKey());
        assertEquals("Esc", game.controls.backKey());
        game.controls.setTouch(true);
        assertEquals("Use", game.controls.useKey());
        assertEquals("Menu", game.controls.backKey());
        // Down to the settings, whose list of the keys is missing on a touch screen.
        press(Action.DOWN, Action.USE);
        assertEquals("SettingsScreen", game.screen());
    }

    @Test
    void everyScreenOpensAndCloses() {
        game.startNew();
        press(Action.INVENTORY);
        assertEquals("InventoryScreen", game.screen());
        press(Action.RIGHT, Action.DOWN, Action.INVENTORY);
        assertTrue(game.isPlaying());
        press(Action.MAP);
        assertEquals("MapScreen", game.screen());
        press(Action.BACK, Action.BACK);
        assertEquals("PauseScreen", game.screen());
        press(Action.BACK);
        assertTrue(game.isPlaying());
    }

    @Test
    void theWorldStandsStillDuringAPause() {
        game.startNew();
        game.pause();
        long steps = game.world().steps();
        press(Action.LEFT, Action.LEFT);
        assertEquals(steps, game.world().steps());
    }

    @Test
    void theMerchantBuysAndSells() {
        game.startNew();
        game.world().player().inventory.earn(12);
        game.world().emit(Event.Kind.SHOP, "merchant", 0, 0);
        game.update();
        assertEquals("ShopScreen", game.screen());
        press(Action.USE);
        assertEquals(1, game.world().player().inventory.count(Item.POTION));
        assertEquals(2, game.world().player().inventory.gold());
        press(Action.USE);
        assertEquals(2, game.world().player().inventory.gold(), "not enough for a second one");
        press(Action.RIGHT, Action.USE);
        assertFalse(game.world().player().inventory.has(Item.POTION));
        assertEquals(2 + Item.POTION.worth, game.world().player().inventory.gold());
    }

    @Test
    void theGameContinuesAfterLeaving() {
        game.startNew();
        game.world().player().inventory.earn(33);
        game.world().emit(Event.Kind.SAVE, "", 0, 0);
        game.update();
        Game later = new Game(Audio.SILENT, folder, () -> { });
        assertTrue(later.resume());
        assertEquals(33, later.world().player().inventory.gold());
    }

    @Test
    void closingTheWindowKeepsTheProgressButNotInTheMiddleOfAConversation() {
        game.startNew();
        game.world().emit(Event.Kind.CONVERSATION, "elder", 0, 0);
        game.update();
        game.leave();
        assertFalse(new Game(Audio.SILENT, folder, () -> { }).resume());
        while (!game.isPlaying()) press(Action.USE);
        game.leave();
        Game later = new Game(Audio.SILENT, folder, () -> { });
        assertTrue(later.resume());
        assertTrue(later.world().hasFlag("met-elder"));
    }

    @Test
    void defeatOffersANewAttempt() {
        game.startNew();
        game.world().emit(Event.Kind.DEFEAT, "", 0, 0);
        for (int i = 0; i < 200; i++) game.update();
        assertEquals("DefeatScreen", game.screen());
        press(Action.USE);
        assertEquals("TitleScreen", game.screen(), "without a saved game there is only the title");
    }

    @Test
    void heldKeysCountOnce() {
        Controls controls = new Controls();
        controls.press(Action.USE);
        controls.press(Action.USE);
        controls.next();
        assertTrue(controls.isPressed(Action.USE));
        controls.next();
        assertFalse(controls.isPressed(Action.USE));
        assertTrue(controls.isHeld(Action.USE));
    }
}
