package game.constants;

public enum PropConstants {
    //PROPS INDEX DEFINITIONS
    NOTHING(0, null),
    TREE(1, "/resources/textures/props/tree.png"),
    DRYTREE(2, "/resources/textures/props/drytree.png"),
    TRUNK(3, "/resources/textures/props/trunk.png"),
    STONEWALL(4, "/resources/textures/props/stonewall.png"),
    HUT(5, "/resources/textures/props/hut.png"),
    DESK(6, "/resources/textures/props/desk.png"),
    CHEST(7, "/resources/textures/props/chest.png"),
    CHEST_OPEN(8, "/resources/textures/props/chest_opened.png"),
    STAIRS_UP(9, "/resources/textures/props/stairs_up.png"),
    STAIRS_DOWN(10, "/resources/textures/props/stairs_down.png");

    private final int index;
    private final String dir;

    PropConstants(int index, String dir) {
        this.index = index;
        this.dir = dir;
    }

    public int getIndex() {
        return index;
    }

    public String getDirectory() {
        return dir;
    }
}
