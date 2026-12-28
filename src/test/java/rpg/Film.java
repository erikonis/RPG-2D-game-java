package rpg;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;

import rpg.audio.Audio;
import rpg.screen.Controls.Action;
import rpg.screen.Game;
import rpg.world.Enemy;
import rpg.world.Entity;
import rpg.world.Intent;

/**
 * Lets the bot play with keys and writes selected scenes, 60 pictures per second, as raw BGR data. A program such as
 * ffmpeg turns them into a film. Every key goes the same way as that of a person.
 */
final class Film extends Bot {
    private static final int FADE = 14;

    /** A scene lasts some seconds, and starts when its condition is met in a part of the quest. */
    private record Scene(int part, BooleanSupplier start, double seconds) {
    }

    private final Game game;
    private final OutputStream output;
    private final BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_3BYTE_BGR);
    private final List<Scene> scenes;
    private Set<Action> held = EnumSet.noneOf(Action.class);
    private int part;
    /** Steps since the present part of the quest began. */
    private int time;
    private int next;
    private int taken;
    private int length;
    /** Pictures in which the boss is at the edge of its hall. The best film has few of them. */
    private int nearWall;

    private Film(Game game, OutputStream output) {
        super(game.world());
        this.game = game;
        this.output = output;
        scenes = List.of(
                new Scene(0, () -> true, 6),
                new Scene(4, () -> time > 60, 7),
                new Scene(9, () -> time > 10, 6),
                new Scene(15, () -> time > 30, 9),
                new Scene(15, () -> bossHealth() <= 9, 7),
                new Scene(18, () -> time > 240, 10));
    }

    /** Arguments: the file to write, and the seed of the game. */
    public static void main(String[] arguments) throws IOException {
        Game game = new Game(Audio.SILENT, Files.createTempDirectory("lost-lantern"), () -> { });
        try (OutputStream output = new BufferedOutputStream(Files.newOutputStream(Path.of(arguments[0])))) {
            game.startNew(Long.parseLong(arguments[1]));
            Film film = new Film(game, output);
            Runnable[] quest = PlaythroughTest.quest(film);
            for (film.part = 0; film.part < quest.length && !film.defeated; film.part++) {
                film.time = 0;
                quest[film.part].run();
            }
            film.part = quest.length - 1;
            for (int i = 0; i < 60 * 8; i++) film.frame();
            System.out.printf("seed %s: %s, %d of %d scenes, boss near a wall in %d pictures%n", arguments[1],
                    film.defeated ? "defeated" : game.screen(), film.next, film.scenes.size(), film.nearWall);
        }
    }

    private int bossHealth() {
        for (Entity entity : world.level().entities()) if (entity instanceof Enemy enemy && enemy.type.boss) return enemy.health();
        return Integer.MAX_VALUE;
    }

    @Override
    protected void step(Intent intent) {
        Set<Action> wanted = EnumSet.noneOf(Action.class);
        if (intent.dx() < 0) wanted.add(Action.LEFT);
        if (intent.dx() > 0) wanted.add(Action.RIGHT);
        if (intent.dy() < 0) wanted.add(Action.UP);
        if (intent.dy() > 0) wanted.add(Action.DOWN);
        if (intent.attack()) wanted.add(Action.ATTACK);
        if (intent.interact()) wanted.add(Action.USE);
        if (intent.roll()) wanted.add(Action.ROLL);
        if (intent.drink()) wanted.add(Action.DRINK);
        hold(wanted);
        frame();
        // Read what people say: wait until a page is complete, then go on.
        for (int waited = 0; !game.isPlaying() && !game.screen().equals("EndScreen"); waited++) {
            hold(waited % 100 == 99 ? EnumSet.of(Action.USE) : EnumSet.noneOf(Action.class));
            frame();
        }
        defeated = !world.player().isAlive();
        won = game.screen().equals("EndScreen");
    }

    private void hold(Set<Action> wanted) {
        for (Action action : Action.values()) {
            boolean single = action == Action.ATTACK || action == Action.USE || action == Action.ROLL || action == Action.DRINK;
            if (held.contains(action) && (single || !wanted.contains(action))) game.controls.release(action);
            if (wanted.contains(action) && (single || !held.contains(action))) game.controls.press(action);
        }
        held = wanted;
    }

    private void frame() {
        game.update();
        time++;
        if (taken == length) {
            if (next == scenes.size() || scenes.get(next).part != part || !scenes.get(next).start.getAsBoolean()) return;
            length = (int) (scenes.get(next++).seconds * 60);
            taken = 0;
        }
        for (Entity entity : world.level().entities()) {
            if (entity instanceof Enemy enemy && enemy.type.boss && (enemy.y < 80 || enemy.y > 250)) nearWall++;
        }
        Graphics2D g = picture.createGraphics();
        game.draw(g);
        int light = Math.min(taken, length - 1 - taken);
        if (light < FADE) {
            g.setColor(new Color(12, 10, 20, 255 - 255 * light / FADE));
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        }
        g.dispose();
        taken++;
        try {
            output.write(((DataBufferByte) picture.getRaster().getDataBuffer()).getData());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
