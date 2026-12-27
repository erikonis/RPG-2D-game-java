package rpg.world;

/** Something that flies in a straight line until it hits the player or an obstacle. */
public final class Shot extends Entity {
    private static final int LIFE = 200;
    public final String picture;
    public final double speedX;
    public final double speedY;
    private final int damage;
    private int age;

    Shot(String picture, double x, double y, double speedX, double speedY, int damage) {
        super(x, y, 6, 6);
        this.picture = picture;
        this.speedX = speedX;
        this.speedY = speedY;
        this.damage = damage;
    }

    @Override
    public void update(World world) {
        x += speedX;
        y += speedY;
        int column = Level.cell(x);
        int row = Level.cell(y);
        boolean wall = world.level().isBlocked(column, row) && world.level().ground(column, row) != Ground.WATER;
        if (++age > LIFE || wall) {
            remove();
            world.effect("spark", x, y);
        } else if (box().overlaps(world.player().box().grown(1)) && world.player().rolling() == 0) {
            world.player().hurt(world, damage, x - speedX * 8, y - speedY * 8, true);
            remove();
        }
    }

    public int age() {
        return age;
    }
}
