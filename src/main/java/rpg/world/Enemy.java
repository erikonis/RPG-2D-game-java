package rpg.world;

/** An enemy. What it looks like and can do is given by its type, how it behaves by its mind. */
public final class Enemy extends Creature {
    public final EnemyType type;
    /** Where it belongs. It returns there if the player escapes. */
    public final double homeX;
    public final double homeY;
    /** If set, the defeat is remembered and the enemy does not come back. */
    private final String flag;
    private final Mind mind;
    private int alarm;
    private int warning;

    public Enemy(EnemyType type, double x, double y, String flag) {
        super(x, y, type.width, type.height, type.health);
        this.type = type;
        this.homeX = x;
        this.homeY = y;
        this.flag = flag;
        this.mind = type.mind();
    }

    @Override
    public void update(World world) {
        super.update(world);
        if (alarm > 0) alarm--;
        if (warning > 0) warning--;
        mind.think(this, world);
        Player player = world.player();
        if (gapTo(player) < 1.5) player.hurt(world, type.damage, x, y, false);
    }

    /** The area that a weapon can hit. It covers the visible figure, not only its feet. */
    public Box body() {
        return Box.around(x, y - height * 0.4, width + 4, height + 8);
    }

    @Override
    protected double radius() {
        return type.boss ? 22 : super.radius();
    }

    @Override
    protected double lift() {
        // The Ember Spirit is tall. Whoever stands behind it has to remain visible.
        return type.boss ? 8 : 0;
    }

    /** Bats dive through others, everybody else stands beside them. */
    boolean takesSpace() {
        return isAlive() && !isRemoved() && type != EnemyType.BAT;
    }

    /** Whether the figure is white for a moment, because it was hit. */
    public boolean isStruck() {
        return protectedFor > (type.boss ? 14 : 10) - 4;
    }

    @Override
    protected boolean canStandAt(Level level, double dx, double dy) {
        Box next = box().moved(dx, dy);
        for (Portal portal : level.portals()) if (portal.box().overlaps(next)) return false;
        if (!type.flies) return super.canStandAt(level, dx, dy);
        // The Ember Spirit is above the graves, but stays completely inside the walls.
        if (type.boss) return !level.touchesWall(next);
        // Flying enemies cross water, but no walls or trees.
        int column = Level.cell(next.x() + next.width() / 2);
        int row = Level.cell(next.y() + next.height() / 2);
        return !level.isBlocked(column, row) || level.ground(column, row) == Ground.WATER;
    }

    void hurt(World world, int damage, double fromX, double fromY) {
        if (protectedFor > 0 || !isAlive()) return;
        health = Math.max(0, health - damage);
        protectedFor = type.boss ? 14 : 10;
        if (!type.boss) push(fromX, fromY, type == EnemyType.CYCLOPS ? 1.2 : 3);
        world.sound("hit");
        world.effect("spark", x, y - 6);
        world.emit(Event.Kind.NUMBER, String.valueOf(damage), x, y - height - 6);
        if (health == 0) defeat(world);
    }

    private void defeat(World world) {
        remove();
        world.effect(type.boss ? "blast" : "smoke", x, y - 4);
        world.sound(type.boss ? "boss-defeat" : "defeat");
        if (flag != null) world.setFlag(flag);
        world.player().learn(world, type.experience);
        for (int left = type.gold; left > 0; ) {
            int value = left >= 5 ? 5 : 1;
            world.level().add(Pickup.gold(world, x, y, value));
            left -= value;
        }
        if (!type.boss && world.random().nextDouble() < 0.3) world.level().add(Pickup.heart(world, x, y));
        if (type.boss) {
            // What the defeat means is told by the story.
            world.emit(Event.Kind.CONVERSATION, type.id(), x, y);
            for (Entity entity : world.level().entities()) {
                if (entity instanceof Enemy other && other != this) other.vanish(world);
                if (entity instanceof Shot) entity.remove();
            }
        }
    }

    private void vanish(World world) {
        remove();
        world.effect("smoke", x, y - 4);
    }

    void go(World world, double toX, double toY, double speed) {
        double dx = toX - x;
        double dy = toY - y;
        double distance = Math.hypot(dx, dy);
        if (distance < 0.5) return;
        walk(world.level(), dx, dy, Math.min(speed, distance));
    }

    boolean sees(Player player, World world, double range) {
        return player.isAlive() && distanceTo(player) < range && world.level().canSee(x, y, player.x, player.y);
    }

    /** Shows the exclamation mark for a moment. */
    void notice(World world) {
        alarm = 40;
        world.sound("alert");
    }

    /** Flashes before a strong attack, so that the player can react. */
    void warn(int steps) {
        warning = steps;
    }

    public boolean isAlarmed() {
        return alarm > 0;
    }

    public boolean isWarning() {
        return warning > 0;
    }
}
