package rpg.world;

/**
 * An unmoving thing such as a tree or a house, placed by its upper left cell.
 *
 * @param solidRows number of rows, counted from below, that block the way
 */
public record Prop(String name, int column, int row, int width, int height, int solidRows) {

    public double baseline() {
        // Things that lie flat on the ground are drawn below everyone who walks over them.
        return solidRows == 0 ? row * Level.CELL : (row + height) * Level.CELL;
    }
}
