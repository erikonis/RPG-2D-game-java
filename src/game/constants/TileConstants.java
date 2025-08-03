package game.constants;

public enum TileConstants {

    //TILESET INDEX DEFINITIONS
    NOTHING(-1, null, false),
    EARTH(0, "/resources/textures/tiles/earth.png", false),
    FLOOR(1, "/resources/textures/tiles/floor.png", false),
    GRASS (2, "/resources/textures/tiles/grass.png", false),
    GRASS2(3,"/resources/textures/tiles/grass2.png", false),
    ROAD(4, "/resources/textures/tiles/road.png", false),
    SAND(5, "/resources/textures/tiles/sand.png", false),
    STONE(6, "/resources/textures/tiles/stone.png", true),
    WATER(7, "/resources/textures/tiles/water.png", true),
    WATER2(8, "/resources/textures/tiles/water2.png", true);

    private final String directory;
    private final int index;
    private final boolean collision;

    TileConstants(int index, String directory, boolean collision) {
        this.index = index;
        this.directory = directory;
        this.collision = collision;
    }

    public String getDirectory() {
        return directory;
    }
    public int getIndex() {
        return index;
    }

    public int getArrayIndex() {
        return index+1;
    }

    public boolean getCollision() {
        return this.collision;
    }
}
