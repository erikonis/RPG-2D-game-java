package rpg.world;

/** Anything that has a place in a level. The position is the centre of the area it occupies on the ground. */
public abstract class Entity {
    public double x;
    public double y;
    public final double width;
    public final double height;
    private boolean removed;

    protected Entity(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public Box box() {
        return Box.around(x, y, width, height);
    }

    /** Entities with a lower edge further down are drawn in front of the others. */
    public double baseline() {
        return y + height / 2;
    }

    /** Whether others have to walk around it. */
    public boolean solid() {
        return false;
    }

    /** Called once per step, 60 times per second. */
    public void update(World world) {
    }

    /** Called when the player stands in front of it and presses the key for actions. */
    public void interact(World world) {
    }

    /** What the action would do, for the hint on the screen. Null if there is nothing to do. */
    public String hint(World world) {
        return null;
    }

    public void remove() {
        removed = true;
    }

    public boolean isRemoved() {
        return removed;
    }

    public double distanceTo(Entity other) {
        return Math.hypot(other.x - x, other.y - y);
    }
}
