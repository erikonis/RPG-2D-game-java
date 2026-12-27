package rpg.world;

import rpg.item.Item;

/** A locked door. It needs a key, which stays in the lock. */
public final class Gate extends Entity {
    public final Item key;
    private final String flag;

    Gate(double x, double y, Item key, String flag) {
        super(x, y, Level.CELL, Level.CELL);
        this.key = key;
        this.flag = flag;
    }

    @Override
    public boolean solid() {
        return true;
    }

    @Override
    public void interact(World world) {
        if (world.player().inventory.take(key, 1)) {
            world.setFlag(flag);
            world.sound("door");
            world.effect("smoke", x, y);
            world.message("Unlocked with the " + key.title);
            remove();
            world.emit(Event.Kind.SAVE, "", x, y);
        } else {
            world.message("Locked. It needs a " + key.title + ".");
            world.sound("cancel");
        }
    }

    @Override
    public String hint(World world) {
        return world.player().inventory.has(key) ? "Unlock" : "Locked";
    }
}
