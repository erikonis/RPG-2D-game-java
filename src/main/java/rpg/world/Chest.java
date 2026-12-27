package rpg.world;

import rpg.item.Item;

/** A chest with items or gold. It stays open for good. */
public final class Chest extends Entity {
    private final String flag;
    private final Item item;
    private final int count;
    private boolean open;

    /** @param item what is inside, or null for gold */
    Chest(double x, double y, String flag, Item item, int count, boolean open) {
        super(x, y, 14, 10);
        this.flag = flag;
        this.item = item;
        this.count = count;
        this.open = open;
    }

    @Override
    public boolean solid() {
        return true;
    }

    @Override
    public void interact(World world) {
        if (open) return;
        open = true;
        world.setFlag(flag);
        if (item == null) {
            world.player().inventory.earn(count);
            world.message("Found " + count + " gold");
        } else {
            world.give(item, count);
        }
        world.sound("secret");
        world.emit(Event.Kind.SAVE, "", x, y);
    }

    @Override
    public String hint(World world) {
        return open ? null : "Open";
    }

    public boolean isOpen() {
        return open;
    }

    /** Important chests look different. */
    public boolean isLarge() {
        return item != null && item.kind != Item.Kind.FOOD;
    }
}
