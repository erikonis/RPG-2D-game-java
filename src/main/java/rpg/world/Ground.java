package rpg.world;

/** The kinds of ground, with the characters that stand for them in the map files. */
public enum Ground {
    GRASS('.', false), PATH('=', false), BRIDGE('_', false), WATER('~', true), WALL('#', true);

    public final char symbol;
    public final boolean solid;

    Ground(char symbol, boolean solid) {
        this.symbol = symbol;
        this.solid = solid;
    }

    /** The ground for a character, or null if the character means something else. */
    public static Ground of(char symbol) {
        for (Ground ground : values()) if (ground.symbol == symbol) return ground;
        return null;
    }
}
