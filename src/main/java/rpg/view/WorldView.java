package rpg.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import rpg.Resources;
import rpg.item.Item;
import rpg.world.Chest;
import rpg.world.Direction;
import rpg.world.Enemy;
import rpg.world.EnemyType;
import rpg.world.Entity;
import rpg.world.Event;
import rpg.world.Gate;
import rpg.world.Ground;
import rpg.world.Level;
import rpg.world.Person;
import rpg.world.Pickup;
import rpg.world.Player;
import rpg.world.Prop;
import rpg.world.Shot;
import rpg.world.World;

/** Draws the world as seen by the camera. It reads the state of the world and never changes it. */
public final class WorldView {
    private static final int CELL = Level.CELL;

    /** Something to draw, with the height of its lower edge that decides the order. */
    private record Layer(double baseline, Runnable drawing) {
    }

    private record Picture(String sheet, int column, int row) {
    }

    private static final Map<String, Picture> PROPS = props();

    private final int width;
    private final int height;
    private final boolean withPlayer;
    private final Particles particles = new Particles();
    private final BufferedImage darkness;
    private final Random random = new Random();
    private Level painted;
    private BufferedImage ground;
    private int cameraX;
    private int cameraY;
    private int shake;
    private long time;
    private long lastStep;
    /** Whether the world stands still, for example during a conversation. */
    private boolean still;

    public WorldView(int width, int height) {
        this(width, height, true);
    }

    /** @param withPlayer false to show only the surroundings, as behind the title */
    public WorldView(int width, int height, boolean withPlayer) {
        this.withPlayer = withPlayer;
        this.width = width;
        this.height = height;
        this.darkness = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    private static Map<String, Picture> props() {
        Map<String, Picture> pictures = new HashMap<>();
        for (String line : Resources.lines("/tiles/props.txt")) {
            if (line.isBlank() || line.startsWith("//")) continue;
            String[] words = line.split("\\s+");
            pictures.put(words[0], new Picture("tiles/" + words[1], Integer.parseInt(words[2]), Integer.parseInt(words[3])));
        }
        return pictures;
    }

    /** Moves the effects, which continue while the world stands still. */
    public void update(World world) {
        time++;
        still = world.steps() == lastStep;
        lastStep = world.steps();
        particles.update();
        if (shake > 0) shake--;
        String theme = world.level().theme;
        if (theme.equals("forest") && time % 24 == 0) particles.leaf(cameraX + random.nextInt(width + 80), cameraY - 8 + random.nextInt(height / 2));
        if (theme.equals("crypt") && time % 5 == 0) particles.ember(cameraX + random.nextInt(width), cameraY + random.nextInt(height));
        for (Entity entity : world.level().entities()) {
            if (entity instanceof Enemy enemy && enemy.type.id().matches("flame|ember-spirit") && time % 6 == 0) {
                particles.ember(enemy.x + random.nextInt(20) - 10, enemy.y - 8);
            }
        }
    }

    public void show(Event event) {
        switch (event.kind()) {
            case EFFECT -> {
                particles.effect(event.text(), event.x(), event.y());
                if (event.text().equals("blast")) shake = 40;
            }
            case NUMBER -> {
                particles.number(event.text(), event.x(), event.y());
                if (event.text().startsWith("-")) shake = 10;
            }
            case LEVEL -> particles.clear();
            default -> { }
        }
    }

    public BufferedImage ground(World world) {
        if (painted != world.level()) {
            painted = world.level();
            ground = GroundPainter.paint(painted);
        }
        return ground;
    }

    public void draw(Graphics2D g, World world) {
        Level level = world.level();
        BufferedImage floor = ground(world);
        placeCamera(world);
        g.setColor(new Color(0x141B1B));
        g.fillRect(0, 0, width, height);
        AffineTransform before = g.getTransform();
        g.translate(-cameraX, -cameraY);
        g.drawImage(floor, 0, 0, null);
        if (level.theme.equals("village") || level.theme.equals("forest")) ripples(g, level);

        List<Layer> layers = new ArrayList<>();
        for (Prop prop : level.props()) if (visible(prop)) layers.add(new Layer(prop.baseline(), () -> prop(g, world, prop)));
        for (Entity entity : level.entities()) {
            if (visible(entity)) layers.add(new Layer(entity.baseline(), () -> entity(g, world, entity)));
        }
        if (withPlayer) layers.add(new Layer(world.player().baseline(), () -> hurtOrWhole(g, world.player())));
        layers.sort(Comparator.comparingDouble(Layer::baseline));
        for (Layer layer : layers) layer.drawing.run();

        particles.draw(g);
        g.setTransform(before);
        light(g, world);
    }

    private void placeCamera(World world) {
        Level level = world.level();
        // The hall of the boss has some room around it, so that neither the boss nor its bar covers the other.
        int above = level.theme.equals("crypt") ? 24 : 0;
        int below = level.theme.equals("crypt") ? 34 : 0;
        cameraX = camera(world.player().x, width, level.columns * CELL);
        cameraY = camera(world.player().y - 6 + above, height, above + level.rows * CELL + below) - above;
        if (shake > 0) {
            int force = Math.min(3, 1 + shake / 8);
            cameraX += random.nextInt(2 * force + 1) - force;
            cameraY += random.nextInt(2 * force + 1) - force;
        }
    }

    /** Follows the player, but does not look beyond the edge of the map. Small rooms stand in the centre. */
    private static int camera(double centre, int view, int size) {
        if (size <= view) return (size - view) / 2;
        return (int) Math.round(Math.max(0, Math.min(size - view, centre - view / 2.0)));
    }

    private boolean visible(Prop prop) {
        int x = prop.column() * CELL;
        int y = prop.row() * CELL;
        return x < cameraX + width && x + prop.width() * CELL > cameraX && y < cameraY + height && y + prop.height() * CELL > cameraY;
    }

    private boolean visible(Entity entity) {
        return Math.abs(entity.x - cameraX - width / 2.0) < width / 2.0 + 40 && Math.abs(entity.y - cameraY - height / 2.0) < height / 2.0 + 40;
    }

    private void ripples(Graphics2D g, Level level) {
        for (int row = Math.max(0, cameraY / CELL); row <= (cameraY + height) / CELL; row++) {
            for (int column = Math.max(0, cameraX / CELL); column <= (cameraX + width) / CELL; column++) {
                if ((column * 7 + row * 13) % 11 != 0 || level.ground(column, row) != Ground.WATER || level.ground(column + 1, row) != Ground.WATER
                        || level.ground(column - 1, row) != Ground.WATER || level.ground(column, row - 1) != Ground.WATER) continue;
                g.drawImage(Images.frame("tiles/ripples", (int) (time / 14 + column) % 4, 0, 16, 16), column * CELL, row * CELL, null);
            }
        }
    }

    private void prop(Graphics2D g, World world, Prop prop) {
        String name = prop.name().equals("tree") && world.level().theme.equals("forest") ? "pine" : prop.name();
        Picture picture = PROPS.get(name);
        int x = prop.column() * CELL;
        int y = prop.row() * CELL;
        if (prop.name().equals("tree")) {
            // Trees stand on a grid. A small shift hides it.
            x += (prop.column() * 7 + prop.row() * 5) % 7 - 3;
            y += (prop.column() * 3 + prop.row() * 11) % 7 - 3;
        }
        g.drawImage(Images.cells(picture.sheet, picture.column, picture.row, prop.width(), prop.height()), x, y, null);
        if (name.equals("lantern") && world.hasFlag("lantern-lit")) {
            g.drawImage(Images.frame("effects/fireball", (int) (time / 8 % 4), 0, 16, 16), x, y + 2, null);
        }
    }

    private void shadow(Graphics2D g, double x, double y) {
        g.drawImage(Images.get("actors/shadow"), (int) Math.round(x) - 6, (int) Math.round(y) - 3, null);
    }

    private void entity(Graphics2D g, World world, Entity entity) {
        int x = (int) Math.round(entity.x);
        int y = (int) Math.round(entity.y);
        if (entity instanceof Enemy enemy) {
            enemy(g, enemy, x, y);
        } else if (entity instanceof Person person) {
            if (person.alive) person(g, person, x, y);
        } else if (entity instanceof Chest chest) {
            String sheet = chest.isLarge() ? "items/big-chest" : "items/chest";
            int tall = Images.get(sheet).getHeight();
            g.drawImage(Images.frame(sheet, chest.isOpen() ? 1 : 0, 0, 16, tall), x - 8, y + 6 - tall, null);
        } else if (entity instanceof Gate gate) {
            g.drawImage(Images.cells("tiles/element", gate.key == Item.GOLD_KEY ? 8 : 9, 13, 1, 1), x - 8, y - 8, null);
        } else if (entity instanceof Pickup pickup) {
            if (!pickup.isVisible()) return;
            int bounce = (int) Math.abs(Math.sin(pickup.age() * 0.12) * 3);
            BufferedImage image = pickup.picture.equals("coin") ? Images.frame("items/coin", pickup.age() / 8 % 4, 0, 10, 10) : Images.get("items/heart");
            g.drawImage(image, x - image.getWidth() / 2, y - 6 - bounce, null);
        } else if (entity instanceof Shot shot) {
            AffineTransform before = g.getTransform();
            g.translate(shot.x, shot.y);
            // In the pictures the shots fly downwards.
            g.rotate(Math.atan2(shot.speedY, shot.speedX) - Math.PI / 2);
            g.drawImage(Images.frame("effects/" + shot.picture, shot.age() / 5 % 4, 0, 16, 16), -8, -8, null);
            g.setTransform(before);
        }
    }

    private void person(Graphics2D g, Person person, int x, int y) {
        shadow(g, x, y + 5);
        if (person.id.equals("cat")) {
            g.drawImage(Images.frame("actors/cat", person.age() / 30 % 2, 0, 16, 16), x - 8, y - 11, null);
            return;
        }
        // People breathe: now and then they are one pixel lower.
        int breath = person.age() / 32 % 2;
        g.drawImage(Images.frame("actors/" + person.id, person.facing.ordinal(), 0, 16, 16), x - 8, y - 11 + breath, null);
    }

    private void enemy(Graphics2D g, Enemy enemy, int x, int y) {
        boolean flash = enemy.isStruck() || enemy.isWarning() && enemy.age() % 8 < 4;
        if (enemy.type == EnemyType.EMBER_SPIRIT) {
            BufferedImage image = Images.frame("actors/ember-idle", enemy.age() / 7 % 5, 0, 50, 50);
            int hover = (int) Math.round(Math.sin(enemy.age() * 0.07) * 2);
            g.setColor(new Color(20, 27, 27, 110));
            g.fillOval(x - 16, y + 5, 32, 9);
            g.drawImage(flash ? Images.white(image) : image, x - 25, y - 38 + hover, null);
            return;
        }
        shadow(g, x, y + enemy.height / 2 + 1);
        BufferedImage image = Images.frame("actors/" + enemy.type.id(), enemy.facing.ordinal(), enemy.age() / 9 % 4, 16, 16);
        int lift = enemy.type.flies ? 5 + (int) Math.round(Math.sin(enemy.age() * 0.15) * 2) : 0;
        int left = x - 8;
        int top = (int) Math.round(enemy.y + enemy.height / 2) - 15 - lift;
        g.drawImage(flash ? Images.white(image) : image, left, top, null);
        if (enemy.isAlarmed()) Text.shadowed(g, "!", x - 1, top - 9, Text.GOLD);
        if (enemy.health() < enemy.maxHealth()) {
            g.setColor(new Color(0x141B1B));
            g.fillRect(x - 8, top - 4, 16, 3);
            g.setColor(new Color(0xE5484D));
            g.fillRect(x - 7, top - 3, Math.max(1, 14 * enemy.health() / enemy.maxHealth()), 1);
        }
    }

    /** After harm the player flickers, but can always be seen. */
    private void hurtOrWhole(Graphics2D g, Player player) {
        boolean pale = !still && player.isAlive() && player.isProtected() && player.rolling() == 0 && player.age() % 10 < 5;
        Composite before = g.getComposite();
        if (pale) g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        player(g, player);
        g.setComposite(before);
    }

    private void player(Graphics2D g, Player player) {
        int x = (int) Math.round(player.x);
        int y = (int) Math.round(player.y);
        shadow(g, x, y + 4);
        int column = player.facing.ordinal();
        if (!player.isAlive()) {
            g.drawImage(Images.frame("actors/hero-dead", 0, 0, 32, 32), x - 16, y - 20, null);
            return;
        }
        BufferedImage image;
        if (player.rolling() > 0) {
            image = Images.frame("actors/hero-roll", column, (Player.ROLL_STEPS - player.rolling()) / 3 % 3, 32, 32);
        } else if (player.attacking() > 0) {
            int since = Player.ATTACK_STEPS - player.attacking();
            boolean behind = player.facing == Direction.UP;
            if (behind) blow(g, player, since);
            g.drawImage(Images.frame("actors/hero-attack", column, Math.min(3, since / 4), 32, 32), x - 16, y - 20, null);
            if (!behind) blow(g, player, since);
            return;
        } else {
            image = Images.frame(player.isMoving() ? "actors/hero-walk" : "actors/hero-idle", column, player.age() / (player.isMoving() ? 7 : 16) % 4, 32, 32);
        }
        g.drawImage(image, x - 16, y - 20, null);
    }

    /** The weapon in the hand and the trace it leaves in the air. */
    private void blow(Graphics2D g, Player player, int since) {
        Item weapon = player.inventory.weapon();
        if (weapon == null) return;
        AffineTransform before = g.getTransform();
        g.translate(player.x, player.y - 4);
        g.rotate(switch (player.facing) {
            case DOWN -> 0;
            case LEFT -> Math.PI / 2;
            case UP -> Math.PI;
            case RIGHT -> -Math.PI / 2;
        });
        int frame = since / 3;
        if (frame < 6) g.drawImage(Images.frame("effects/slash", frame, 0, 38, 34), -19, -5, null);
        BufferedImage image = Images.get("items/" + weapon.id());
        g.rotate(Math.PI + 0.9 - Math.min(1, since / 8.0) * 1.8);
        g.drawImage(image, -image.getWidth() / 2, -9 - image.getHeight(), null);
        g.setTransform(before);
    }

    /** Below the ground it is dark, except around the player and everything that burns. */
    private void light(Graphics2D g, World world) {
        String theme = world.level().theme;
        if (theme.equals("forest")) {
            g.setColor(new Color(16, 40, 66, 46));
            g.fillRect(0, 0, width, height);
            return;
        }
        if (theme.equals("village") && !world.hasFlag("lantern-lit")) {
            g.setColor(new Color(40, 36, 92, 52));
            g.fillRect(0, 0, width, height);
            return;
        }
        if (!theme.equals("cave") && !theme.equals("crypt")) return;
        Graphics2D d = darkness.createGraphics();
        d.setComposite(AlphaComposite.Src);
        d.setColor(new Color(14, 10, 26, theme.equals("cave") ? 205 : 120));
        d.fillRect(0, 0, width, height);
        d.setComposite(AlphaComposite.DstOut);
        lamp(d, world.player().x, world.player().y - 6, 92 + Math.sin(time * 0.08) * 2);
        for (Entity entity : world.level().entities()) {
            if (entity instanceof Shot) lamp(d, entity.x, entity.y, 30);
            if (entity instanceof Enemy enemy && enemy.type == EnemyType.FLAME) lamp(d, enemy.x, enemy.y - 6, 46);
            if (entity instanceof Enemy enemy && enemy.type.boss) lamp(d, enemy.x, enemy.y - 14, 120);
        }
        for (Prop prop : world.level().props()) {
            if (prop.name().endsWith("crystal")) lamp(d, (prop.column() + 0.5) * CELL, (prop.row() + 0.5) * CELL, 30);
            if (prop.name().equals("statue")) lamp(d, (prop.column() + 1) * CELL, (prop.row() + 1) * CELL, 44);
        }
        d.dispose();
        Composite before = g.getComposite();
        g.drawImage(darkness, 0, 0, null);
        g.setComposite(before);
    }

    private void lamp(Graphics2D d, double x, double y, double radius) {
        float centreX = (float) (x - cameraX);
        float centreY = (float) (y - cameraY);
        if (centreX < -radius || centreY < -radius || centreX > width + radius || centreY > height + radius) return;
        d.setPaint(new RadialGradientPaint(centreX, centreY, (float) radius, new float[] {0, 0.55f, 1},
                new Color[] {new Color(0, 0, 0, 255), new Color(0, 0, 0, 170), new Color(0, 0, 0, 0)}));
        d.fillRect((int) (centreX - radius), (int) (centreY - radius), (int) radius * 2, (int) radius * 2);
    }

    /** Where a point of the world is on the screen. */
    public int screenX(double x) {
        return (int) Math.round(x) - cameraX;
    }

    public int screenY(double y) {
        return (int) Math.round(y) - cameraY;
    }
}
