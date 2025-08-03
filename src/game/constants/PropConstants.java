package game.constants;

public enum PropConstants {
    //PROPS INDEX DEFINITIONS
    NOTHING(-1, null, false),
    CHEST(0, "/resources/textures/props/chest.png", true),
    CHEST_OPEN(1, "/resources/textures/props/chest_opened.png", false),
    DESK(2, "/resources/textures/props/desk.png", true),
    DRYTREE(3, "/resources/textures/props/drytree.png", true),
    HUT(4, "/resources/textures/props/hut.png", false),
    STAIRS_DOWN(5, "/resources/textures/props/stairs_down.png", false),
    STAIRS_UP(6, "/resources/textures/props/stairs_up.png", false),
    STONEWALL(7, "/resources/textures/props/stonewall.png", false),
    TREE(8, "/resources/textures/props/tree.png", true),
    TRUNK(9, "/resources/textures/props/trunk.png", false);

    private final int index;
    private final String dir;
    private final boolean collision;

    PropConstants(int index, String dir, boolean collision) {
        this.index = index;
        this.dir = dir;
        this.collision = collision;
    }

    public int getIndex() {
        return index;
    }

    public int getArrayIndex() {
        return index+1;
    }

    public String getDirectory() {
        return dir;
    }

    public boolean getCollision() {
        return this.collision;
    }
}
