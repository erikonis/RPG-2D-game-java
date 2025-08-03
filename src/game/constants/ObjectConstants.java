package game.constants;

public enum ObjectConstants {
    //PROPS INDEX DEFINITIONS
    NOTHING(-1, null, false),
    DIAMOND(0, "/resources/textures/objects/blueheart.png", false),
    BOOTS(1, "/resources/textures/objects/boots.png", false),
    COIN_BRONZE(2, "/resources/textures/objects/coin_bronze.png", false),
    DOOR(3, "/resources/textures/objects/door.png", true),
    DOOR_IRON(4, "/resources/textures/objects/door_iron.png", true),
    DOOR_IRON_OPEN(5, "/resources/textures/objects/door_iron_open.png", false),
    DOOR_OPEN(6, "/resources/textures/objects/door_open.png", false),
    KEY(7, "/resources/textures/objects/key.png", false),
    LANTERN(8, "/resources/textures/objects/lantern.png", false),
    SHIELD_BLUE(9, "/resources/textures/objects/shield_blue.png", false),
    SHIELD_WOOD(10, "/resources/textures/objects/shield_wood.png", false),
    SWORD(11, "/resources/textures/objects/sword_normal.png", false),
    TENT(12, "/resources/textures/objects/tent.png", false);

    private final int index;
    private final String dir;
    private final boolean collision;

    ObjectConstants(int index, String dir, boolean collision) {
        this.index = index;
        this.dir = dir;
        this.collision = collision;
    }

    public int getIndex() {
        return index;
    }

    public String getDirectory() {
        return dir;
    }

    public boolean getCollision() {
        return this.collision;
    }
}
