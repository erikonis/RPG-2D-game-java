package rpg;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import rpg.audio.Audio;
import rpg.item.Item;
import rpg.screen.Controls.Action;
import rpg.screen.Game;
import rpg.world.Direction;
import rpg.world.Event;
import rpg.world.World;

/** Draws pictures of the game into a folder, without opening a window. Used for the README and to check the look. */
public final class Pictures {
    private static final int SCALE = 2;
    private final Game game;
    private final Path folder;

    private Pictures(Path folder) throws IOException {
        this.folder = Files.createDirectories(folder);
        this.game = new Game(Audio.SILENT, Files.createTempDirectory("lost-lantern"), () -> { });
    }

    public static void main(String[] arguments) throws IOException {
        new Pictures(Path.of(arguments[0])).draw();
    }

    private void draw() throws IOException {
        run(30);
        save("01-title");
        game.startNew();
        run(60);
        save("02-village");

        World world = game.world();
        world.enterAt("village", 25 * 16 + 8, 10 * 16);
        run(2);
        world.player().facing = Direction.UP;
        tap(Action.USE);
        run(70);
        save("03-conversation");
        while (!game.isPlaying()) tap(Action.USE);

        world.player().inventory.add(Item.SWORD, 1);
        world.player().inventory.add(Item.SHIELD, 1);
        world.player().inventory.add(Item.POTION, 3);
        world.player().inventory.earn(47);
        tap(Action.INVENTORY);
        run(2);
        save("04-inventory");
        tap(Action.BACK);
        tap(Action.MAP);
        run(2);
        save("05-map");
        tap(Action.BACK);

        world.enter("shop", "door");
        run(200);
        save("06-shop");
        world.emit(Event.Kind.SHOP, "merchant", 0, 0);
        run(3);
        save("07-goods");
        tap(Action.RIGHT);
        run(1);
        save("07-sell");
        tap(Action.BACK);
        place("elder-house", 6, 6, "08-house");

        world.enterAt("forest", 11 * 16, 20 * 16);
        run(200);
        world.player().facing = Direction.UP;
        tap(Action.ATTACK);
        run(6);
        save("09-forest");
        place("forest", 36, 23, "10-bridge");
        place("forest", 53, 14, "11-mine");
        place("cave", 28, 35, "12-cave");
        place("cave", 45, 24, "13-lake");
        place("crypt", 13, 13, "14-boss");
        place("crypt", 13, 4, "14-stairs");
        place("village", 11, 25, "15-village-west");
        place("village", 37, 18, "16-village-east");
    }

    private void place(String level, int column, int row, String name) throws IOException {
        game.world().enterAt(level, column * 16 + 8, row * 16 + 8);
        run(170);
        save(name);
    }

    private void run(int steps) {
        for (int i = 0; i < steps; i++) game.update();
    }

    private void tap(Action action) {
        game.controls.press(action);
        game.update();
        game.controls.release(action);
    }

    private void save(String name) throws IOException {
        BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = picture.createGraphics();
        game.draw(g);
        g.dispose();
        BufferedImage large = new BufferedImage(Game.WIDTH * SCALE, Game.HEIGHT * SCALE, BufferedImage.TYPE_INT_RGB);
        g = large.createGraphics();
        g.drawImage(picture, 0, 0, large.getWidth(), large.getHeight(), null);
        g.dispose();
        ImageIO.write(large, "png", folder.resolve(name + ".png").toFile());
    }
}
