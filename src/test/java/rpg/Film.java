package rpg;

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
import java.util.Set;

import rpg.audio.Audio;
import rpg.screen.Controls.Action;
import rpg.screen.Game;
import rpg.world.Intent;

/**
 * Lets the bot play with keys and writes the pictures of selected parts, 30 per second, as raw BGR data.
 * A program such as ffmpeg turns them into a film. Every key goes the same way as that of a person.
 */
final class Film extends Bot {
    private final Game game;
    private final OutputStream output;
    private final BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_3BYTE_BGR);
    private Set<Action> held = EnumSet.noneOf(Action.class);
    private long time;
    /** Pictures still to be taken. */
    private int recording;

    private Film(Game game, OutputStream output) {
        super(game.world());
        this.game = game;
        this.output = output;
    }

    public static void main(String[] arguments) throws IOException {
        Game game = new Game(Audio.SILENT, Files.createTempDirectory("lost-lantern"), () -> { });
        try (OutputStream output = new BufferedOutputStream(Files.newOutputStream(Path.of(arguments[0])))) {
            game.startNew();
            Film film = new Film(game, output);
            // Seconds to show from the beginning of each part of the quest.
            int[] seconds = {5, 0, 1, 0, 8, 0, 0, 2, 0, 4, 5, 0, 0, 0, 0, 13, 0, 0, 0};
            Runnable[] quest = PlaythroughTest.quest(film);
            for (int i = 0; i < quest.length && !film.defeated; i++) {
                film.recording = seconds[i] * 30;
                quest[i].run();
                System.out.println("part " + i + ", second " + film.time / 60 + ", " + game.screen());
            }
            film.recording = 30 * 4;
            film.frames(60 * 4);
            System.out.println(film.defeated ? "defeated" : "last screen: " + game.screen());
        }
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
        frames(1);
        // Read what people say: wait until a page is complete, then go on.
        for (int waited = 0; !game.isPlaying() && !game.screen().equals("EndScreen"); waited++) {
            hold(waited % 110 == 109 ? EnumSet.of(Action.USE) : EnumSet.noneOf(Action.class));
            frames(1);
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

    private void frames(int count) {
        for (int i = 0; i < count; i++) {
            game.update();
            if (++time % 2 != 0 || recording == 0) continue;
            recording--;
            Graphics2D g = picture.createGraphics();
            game.draw(g);
            g.dispose();
            try {
                output.write(((DataBufferByte) picture.getRaster().getDataBuffer()).getData());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
