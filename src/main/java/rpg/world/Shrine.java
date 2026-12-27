package rpg.world;

/** A statue that restores all health and saves the game. */
public final class Shrine extends Entity {
    Shrine(double x, double y) {
        super(x, y, 14, 10);
    }

    @Override
    public boolean solid() {
        return true;
    }

    @Override
    public void interact(World world) {
        world.player().heal(world.player().maxHealth());
        world.sound("heal");
        world.effect("heal", world.player().x, world.player().y - 8);
        world.message("Rested. The game was saved.");
        world.emit(Event.Kind.SAVE, "", x, y);
    }

    @Override
    public String hint(World world) {
        return "Rest and save";
    }
}
