package rpg.world;

/** Gold or a heart that lies on the ground. It jumps out of a defeated enemy and is collected by walking over it. */
public final class Pickup extends Entity {
    private static final int LIFE = 900;
    public final String picture;
    private final int value;
    private double speedX;
    private double speedY;
    private int age;

    private Pickup(String picture, World world, double x, double y, int value) {
        super(x, y, 8, 8);
        this.picture = picture;
        this.value = value;
        double angle = world.random().nextDouble() * Math.PI * 2;
        this.speedX = Math.cos(angle) * 1.4;
        this.speedY = Math.sin(angle) * 1.1;
    }

    static Pickup gold(World world, double x, double y, int value) {
        return new Pickup("coin", world, x, y, value);
    }

    static Pickup heart(World world, double x, double y) {
        return new Pickup("heart", world, x, y, 0);
    }

    @Override
    public void update(World world) {
        age++;
        if (!world.level().touchesBlocked(box().moved(speedX, speedY))) {
            x += speedX;
            y += speedY;
        }
        speedX *= 0.9;
        speedY *= 0.9;
        Player player = world.player();
        if (age > 20 && player.isAlive()) {
            double distance = distanceTo(player);
            if (distance < 34 && distance > 1) {
                x += (player.x - x) / distance * 1.8;
                y += (player.y - y) / distance * 1.8;
            }
            if (box().overlaps(player.box().grown(3))) {
                remove();
                if (value > 0) {
                    player.inventory.earn(value);
                    world.sound("coin");
                } else {
                    player.heal(Player.HEART);
                    world.sound("heal");
                }
            }
        }
        if (age > LIFE) remove();
    }

    public int age() {
        return age;
    }

    /** Blinks before it disappears. */
    public boolean isVisible() {
        return age < LIFE - 180 || age % 10 < 5;
    }
}
