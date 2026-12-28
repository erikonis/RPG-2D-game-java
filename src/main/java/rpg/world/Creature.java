package rpg.world;

/** An entity that lives: it moves, collides, has health and can be hurt. */
public abstract class Creature extends Entity {
    private static final double PUSH_FADE = 0.82;

    public Direction facing = Direction.DOWN;
    protected int health;
    protected int maxHealth;
    /** Steps left in which no further harm is possible. */
    protected int protectedFor;
    private double pushX;
    private double pushY;
    private boolean moving;
    private int age;

    protected Creature(double x, double y, double width, double height, int maxHealth) {
        super(x, y, width, height);
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    @Override
    public void update(World world) {
        age++;
        moving = false;
        if (protectedFor > 0) protectedFor--;
        if (Math.abs(pushX) + Math.abs(pushY) > 0.1) {
            step(world.level(), pushX, pushY);
            pushX *= PUSH_FADE;
            pushY *= PUSH_FADE;
        }
    }

    /** Walks towards a direction. Diagonal steps are as long as straight ones. */
    protected void walk(Level level, double dx, double dy, double speed) {
        double length = Math.hypot(dx, dy);
        if (length == 0) return;
        moving = true;
        facing = Direction.of(dx, dy, facing);
        step(level, dx / length * speed, dy / length * speed);
    }

    /**
     * Moves as far as the surroundings allow. Both axes are checked separately,
     * so a figure that walks diagonally against a wall slides along it.
     */
    protected void step(Level level, double dx, double dy) {
        if (dx != 0 && canStandAt(level, dx, 0)) x += dx;
        if (dy != 0 && canStandAt(level, 0, dy)) y += dy;
    }

    protected boolean canStandAt(Level level, double dx, double dy) {
        return level.isFree(box().moved(dx, dy), this);
    }

    /** Creatures stand on circles that do not overlap. This is the radius. */
    protected double radius() {
        return width / 2;
    }

    /** How far the middle of the circle is above the position. */
    protected double lift() {
        return 0;
    }

    /** The space between the circles of two creatures, negative if they overlap. */
    double gapTo(Creature other) {
        return Math.hypot(other.x - x, other.y - other.lift() - y + lift()) - radius() - other.radius();
    }

    /** Moves away from another creature, at most as fast as a roll, until they stand beside each other. */
    void giveWay(Level level, Creature other, double share) {
        double gap = gapTo(other);
        if (gap >= 0 || share == 0) return;
        double dx = x - other.x;
        double dy = y - lift() - other.y + other.lift();
        double length = Math.hypot(dx, dy);
        if (length < 0.01) {
            dx = length = 1;
            dy = 0;
        }
        double way = Math.min(3, -gap) * share;
        step(level, dx / length * way, dy / length * way);
    }

    protected void push(double fromX, double fromY, double strength) {
        double dx = x - fromX;
        double dy = y - fromY;
        double length = Math.max(1, Math.hypot(dx, dy));
        pushX = dx / length * strength;
        pushY = dy / length * strength;
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public int health() {
        return health;
    }

    public int maxHealth() {
        return maxHealth;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public boolean isMoving() {
        return moving;
    }

    public boolean isProtected() {
        return protectedFor > 0;
    }

    /** Number of steps since it appeared, used to choose the picture of an animation. */
    public int age() {
        return age;
    }
}
