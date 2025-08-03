package game.constants;

public enum MapConstants {

    MAP_DEFAULT("/resources/maps/basic/map.csv", "/resources/maps/basic/props.csv", "/resources/maps/basic/objects.csv"),
    MAP_0("/resources/maps/map0/map.csv", "/resources/maps/map0/props.csv", "/resources/maps/map0/objects.csv");

    private final String map_dir;
    private final String prop_dir;
    private final String obj_dir;

    MapConstants(String mapDir, String propDir, String objDir) {
        this.map_dir = mapDir;
        this.prop_dir = propDir;
        this.obj_dir = objDir;
    }

    public String getMapDir() {
        return map_dir;
    }

    public String getPropDir() {
        return prop_dir;
    }

    public String getObjDir() {
        return obj_dir;
    }
}
