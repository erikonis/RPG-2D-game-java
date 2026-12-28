package rpg.screen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import rpg.item.Item;
import rpg.screen.Controls.Action;
import rpg.story.Story;
import rpg.view.Images;
import rpg.view.Text;
import rpg.view.WorldView;
import rpg.world.Enemy;
import rpg.world.Entity;
import rpg.world.Event;
import rpg.world.Intent;
import rpg.world.Player;
import rpg.world.World;

/** The game itself: passes the intents of the player to the world and shows what happens. */
final class PlayScreen extends Screen {
    private static final int FADE = 24;
    private static final int MESSAGE_TIME = 150;
    private final World world;
    private final WorldView view = new WorldView(Game.WIDTH, Game.HEIGHT);
    private final Deque<String> messages = new ArrayDeque<>();
    private int messageAge;
    private int fade = FADE;
    private int titleTime;
    private int freeze;
    private int defeat;

    PlayScreen(Game game, World world) {
        super(game);
        this.world = world;
        react();
    }

    World world() {
        return world;
    }

    void pause() {
        if (defeat == 0) game.open(new PauseScreen(game, world));
    }

    @Override
    void animate() {
        view.update(world);
        if (fade > 0) fade--;
        if (titleTime > 0) titleTime--;
        if (!messages.isEmpty() && ++messageAge > MESSAGE_TIME) {
            messages.poll();
            messageAge = 0;
        }
    }

    @Override
    void update(Controls controls) {
        if (defeat > 0 && --defeat == 0) {
            game.open(new DefeatScreen(game));
            return;
        }
        // The world stops for a few steps when a blow hits. This makes it feel heavier.
        if (freeze > 0) {
            freeze--;
            return;
        }
        if (controls.cancels()) {
            pause();
            return;
        }
        if (controls.isPressed(Action.INVENTORY)) {
            game.open(new InventoryScreen(game, world));
            return;
        }
        if (controls.isPressed(Action.MAP)) {
            game.open(new MapScreen(game, world, view));
            return;
        }
        world.update(intent(controls));
        react();
        if (game.isPlaying()) game.audio.music(music());
    }

    /** Where a boss was, the music becomes calm after its defeat. */
    private String music() {
        String music = world.level().music;
        return music.equals("boss") && !world.level().isSealed() ? "cave" : music;
    }

    private static Intent intent(Controls controls) {
        int dx = (controls.isHeld(Action.RIGHT) ? 1 : 0) - (controls.isHeld(Action.LEFT) ? 1 : 0);
        int dy = (controls.isHeld(Action.DOWN) ? 1 : 0) - (controls.isHeld(Action.UP) ? 1 : 0);
        return new Intent(dx, dy, controls.isPressed(Action.ATTACK), controls.isPressed(Action.USE),
                controls.isPressed(Action.ROLL), controls.isPressed(Action.DRINK));
    }

    private void react() {
        List<Event> events = world.takeEvents();
        while (!events.isEmpty()) {
            for (Event event : events) react(event);
            // A reaction can cause further events.
            events = world.takeEvents();
        }
    }

    private void react(Event event) {
        view.show(event);
        switch (event.kind()) {
            case SOUND -> {
                game.audio.play(event.text());
                if (event.text().equals("hit") || event.text().equals("hurt")) freeze = 3;
            }
            case MESSAGE -> {
                if (!event.text().equals(messages.peekLast())) messages.add(event.text());
                if (messages.size() > 3) messages.poll();
            }
            case CONVERSATION -> game.open(new ConversationScreen(game, world, game.story.conversation(event.text(), world)));
            case SHOP -> game.open(new ShopScreen(game, world, game.story.shop(event.text())));
            case LEVEL -> {
                fade = FADE;
                titleTime = 140;
            }
            case SAVE -> game.save(world);
            case DEFEAT -> defeat = 70;
            case VICTORY -> game.open(new EndScreen(game, world));
            default -> { }
        }
    }

    @Override
    void draw(Graphics2D g) {
        view.draw(g, world);
        hint(g);
        status(g);
        goal(g);
        boss(g);
        if (!messages.isEmpty()) {
            String message = messages.peek();
            int width = Text.width(message) + 16;
            g.setColor(new Color(20, 16, 30, 190));
            g.fillRect((Game.WIDTH - width) / 2, 164, width, 14);
            Text.draw(g, message, (Game.WIDTH - width) / 2 + 8, 167, Text.LIGHT);
        }
        if (titleTime > 0) Text.centred(g, world.level().title, Game.WIDTH / 2, 56, titleTime > 20 ? Text.LIGHT : Text.MUTED);
        if (fade > 0) {
            g.setColor(new Color(12, 10, 20, 255 * fade / FADE));
            g.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
        }
    }

    private void hint(Graphics2D g) {
        Entity target = world.target();
        if (target == null || !world.player().isAlive() || !game.isPlaying()) return;
        String text = game.controls.useKey() + ": " + target.hint(world);
        Text.centred(g, text, view.screenX(target.x), view.screenY(target.y) - 26, Text.LIGHT);
    }

    private void status(Graphics2D g) {
        Player player = world.player();
        int hearts = (player.maxHealth() + Player.HEART - 1) / Player.HEART;
        for (int i = 0; i < hearts; i++) {
            int quarters = Math.max(0, Math.min(Player.HEART, player.health() - i * Player.HEART));
            g.drawImage(Images.frame("ui/hearts", quarters, 0, 16, 16), 6 + i % 10 * 15, 5 + i / 10 * 13, null);
        }
        int y = 25 + (hearts - 1) / 10 * 13;
        int needed = Player.experienceFor(player.rank());
        g.setColor(new Color(0x141B1B));
        g.fillRect(8, y, 46, 4);
        g.setColor(new Color(0x7FD4F0));
        int done = Player.experienceFor(player.rank() - 1);
        g.fillRect(9, y + 1, needed == 0 ? 44 : 44 * Math.max(0, player.experience() - done) / (needed - done), 2);
        g.drawImage(Images.frame("items/coin", 0, 0, 10, 10), 8, y + 8, null);
        Text.shadowed(g, String.valueOf(player.inventory.gold()), 21, y + 9, Text.LIGHT);
        g.drawImage(Images.get("items/potion"), 46, y + 7, null);
        Text.shadowed(g, String.valueOf(player.inventory.count(Item.POTION)), 58, y + 9, Text.LIGHT);
    }

    private void goal(Graphics2D g) {
        Story.Goal goal = game.story.goal(world);
        if (goal == null) return;
        int width = Text.width(goal.text());
        g.setColor(new Color(20, 16, 30, 130));
        g.fillRect(Game.WIDTH - width - 16, 6, width + 10, 13);
        Text.draw(g, goal.text(), Game.WIDTH - width - 11, 9, Text.LIGHT);
    }

    private void boss(Graphics2D g) {
        for (Entity entity : world.level().entities()) {
            if (!(entity instanceof Enemy enemy) || !enemy.type.boss) continue;
            Text.centred(g, "Ember Spirit", Game.WIDTH / 2, 184, Text.GOLD);
            g.setColor(new Color(0x141B1B));
            g.fillRect(92, 196, 200, 8);
            g.setColor(new Color(0x5A2330));
            g.fillRect(93, 197, 198, 6);
            g.setColor(new Color(0xFF7A3A));
            g.fillRect(93, 197, 198 * enemy.health() / enemy.maxHealth(), 6);
        }
    }
}
