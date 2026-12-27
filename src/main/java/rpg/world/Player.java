package rpg.world;

import java.util.HashSet;
import java.util.Set;

import rpg.item.Inventory;
import rpg.item.Item;

/** The figure of the player. */
public final class Player extends Creature {
    /** Health is counted in quarters of a heart. */
    public static final int HEART = 4;
    public static final int ATTACK_STEPS = 18;
    public static final int ROLL_STEPS = 18;
    public static final int MAX_RANK = 6;
    private static final int ROLL_PAUSE = 24;
    private static final int HURT_PAUSE = 55;
    private static final double WALK_SPEED = 1.5;
    private static final double ROLL_SPEED = 3.1;
    private static final double REACH = 22;

    public final Inventory inventory = new Inventory();
    private final Set<Enemy> struck = new HashSet<>();
    private int attacking;
    private int rolling;
    private int rollPause;
    private double rollX;
    private double rollY;
    private int experience;
    private int rank = 1;
    private int extraHealth;

    public Player(double x, double y) {
        super(x, y, 10, 8, 3 * HEART);
    }

    void act(World world, Intent intent) {
        super.update(world);
        Level level = world.level();
        if (rollPause > 0) rollPause--;
        if (rolling > 0) {
            rolling--;
            step(level, rollX * ROLL_SPEED, rollY * ROLL_SPEED);
            return;
        }
        if (attacking > 0) {
            attacking--;
            strike(world);
            return;
        }
        if (intent.drink()) drink(world);
        if (intent.roll() && rollPause == 0) {
            double length = Math.hypot(intent.dx(), intent.dy());
            rollX = length == 0 ? facing.dx : intent.dx() / length;
            rollY = length == 0 ? facing.dy : intent.dy() / length;
            rolling = ROLL_STEPS;
            rollPause = ROLL_STEPS + ROLL_PAUSE;
            protectedFor = Math.max(protectedFor, ROLL_STEPS);
            world.sound("roll");
            return;
        }
        if (intent.attack() && inventory.weapon() != null) {
            facing = Direction.of(intent.dx(), intent.dy(), facing);
            attacking = ATTACK_STEPS;
            struck.clear();
            world.sound("slash");
            return;
        }
        walk(level, intent.dx(), intent.dy(), WALK_SPEED);
    }

    /** The area in front of the player that a weapon reaches. */
    public Box reach() {
        return Box.around(x + facing.dx * 14, y - 3 + facing.dy * 13, REACH + Math.abs(facing.dy) * 6, REACH + Math.abs(facing.dx) * 6);
    }

    private void strike(World world) {
        int since = ATTACK_STEPS - attacking;
        if (since < 3 || since > 11) return;
        Box reach = reach();
        for (Entity entity : world.level().entities()) {
            // One blow hits each enemy only once.
            if (entity instanceof Enemy enemy && enemy.isAlive() && enemy.body().overlaps(reach) && struck.add(enemy)) {
                enemy.hurt(world, strength(), x, y);
            }
        }
    }

    public int strength() {
        Item weapon = inventory.weapon();
        return (weapon == null ? 0 : weapon.power) + (rank - 1) / 2;
    }

    /** Harm by an enemy. A shield stops shots from the front and halves blows. */
    void hurt(World world, int damage, double fromX, double fromY, boolean shot) {
        if (protectedFor > 0 || !isAlive()) return;
        boolean front = Direction.of(fromX - x, fromY - y, facing) == facing;
        if (inventory.shield() != null && front && attacking == 0) {
            protectedFor = 20;
            push(fromX, fromY, 1.5);
            world.sound("block");
            world.effect("spark", x + facing.dx * 8, y + facing.dy * 8 - 4);
            if (shot) return;
            damage = damage / 2;
            if (damage == 0) return;
        }
        health = Math.max(0, health - damage);
        protectedFor = HURT_PAUSE;
        attacking = 0;
        push(fromX, fromY, 3.2);
        world.sound("hurt");
        world.emit(Event.Kind.NUMBER, "-" + damage, x, y - 18);
        if (health == 0) world.emit(Event.Kind.DEFEAT, "", x, y);
    }

    private void drink(World world) {
        if (health == maxHealth) {
            world.message("You feel fine already.");
        } else if (inventory.take(Item.POTION, 1)) {
            heal(Item.POTION.power);
            world.sound("heal");
            world.effect("heal", x, y - 8);
        } else {
            world.message("No potion left.");
        }
    }

    /** Drinks a potion from the inventory screen. */
    public void drinkPotion(World world) {
        drink(world);
    }

    /** Experience needed for the next rank, or 0 at the highest one. */
    public static int experienceFor(int rank) {
        return rank >= MAX_RANK ? 0 : 12 * rank * (rank + 1) / 2;
    }

    void learn(World world, int amount) {
        experience += amount;
        while (rank < MAX_RANK && experience >= experienceFor(rank)) {
            rank++;
            maxHealth += 2;
            health = maxHealth;
            world.sound("level-up");
            world.message("Rank " + rank + ": more health" + (rank % 2 == 1 ? " and strength" : ""));
            world.effect("heal", x, y - 8);
        }
    }

    public int experience() {
        return experience;
    }

    public int rank() {
        return rank;
    }

    /** Steps left of the present blow, 0 if there is none. */
    public int attacking() {
        return attacking;
    }

    public int rolling() {
        return rolling;
    }

    /** Sets the values of a saved game. */
    public void restore(int health, int experience, int rank, int extraHealth) {
        this.extraHealth = extraHealth;
        this.experience = experience;
        this.rank = Math.max(1, Math.min(MAX_RANK, rank));
        this.maxHealth = 3 * HEART + 2 * (this.rank - 1) + extraHealth;
        this.health = Math.max(1, Math.min(maxHealth, health));
    }

    /** A reward: one more heart for good. */
    public void addHeart() {
        extraHealth += HEART;
        maxHealth += HEART;
        health = maxHealth;
    }

    public int extraHealth() {
        return extraHealth;
    }
}
