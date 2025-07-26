package game.constants;

public enum TileConstants {

    //TILESET INDEX DEFINITIONS
    GRASS (0, "/resources/textures/tiles/grass.png"),
    GRASS2(1,"/resources/textures/tiles/grass2.png"),
    SAND(2, "/resources/textures/tiles/sand.png"),
    EARTH(3, "/resources/textures/tiles/earth.png"),
    WATER(4, "/resources/textures/tiles/water.png"),
    WATER2(5, "/resources/textures/tiles/water2.png"),
    STONE(6, "/resources/textures/tiles/stone.png"),
    ROAD(7, "/resources/textures/tiles/road.png"),
    FLOOR(8, "/resources/textures/tiles/floor.png");

    private final String directory;
    private final int index;

    TileConstants(int index, String directory) {
        this.index = index;
        this.directory = directory;
    }

    public String getDirectory() {
        return directory;
    }
    public int getIndex() {
        return index;
    }
}
