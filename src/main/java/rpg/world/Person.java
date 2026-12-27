package rpg.world;

/** Somebody or something to talk to. The words stand in the story file under the same name. */
public final class Person extends Entity {
    /** Name of the conversation and of the pictures. */
    public final String id;
    /** False for things that can be read, such as signs. They have a prop as picture. */
    public final boolean alive;
    public Direction facing;
    private int age;

    Person(String id, double x, double y, Direction facing, boolean alive) {
        super(x, y, 12, 10);
        this.id = id;
        this.facing = facing;
        this.alive = alive;
    }

    @Override
    public void update(World world) {
        age++;
    }

    @Override
    public boolean solid() {
        return alive;
    }

    @Override
    public void interact(World world) {
        Player player = world.player();
        if (alive) facing = Direction.of(player.x - x, player.y - y, facing);
        world.emit(Event.Kind.CONVERSATION, id, x, y);
    }

    @Override
    public String hint(World world) {
        return alive ? "Talk" : "Look";
    }

    public int age() {
        return age;
    }
}
