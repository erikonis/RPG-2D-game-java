package game.objects;

import game.map.MapManager;
import gui.view.GamePanel;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import static game.constants.GameConstants.TILE_SIZE;

public class ObjectManager {
    GamePanel gp;
    MapManager tm;
    Map<String, Object> nameToObject = new HashMap<>();
    Map<Object, String> objectToName = new HashMap<>();

    public ObjectManager(GamePanel gamePanel, MapManager mapManager) {
        this.gp = gamePanel;
        this.tm = mapManager;
    }

    /**
     * Adds an object to the map at the specified row and column.
     * The object's worldX and worldY are set based on the row and column.
     *
     * @param obj - The object to be added.
     * @param row - The row in which to place the object.
     * @param col - The column in which to place the object.
     * @return true if the object was added successfully, false if out of bounds.
     */
    public boolean add(Object obj, int row, int col) {
        int x = col * TILE_SIZE;
        int y = row * TILE_SIZE;

        if (this.tm.inMap(x, y)) {
            nameToObject.put(obj.name, obj);
            objectToName.put(obj, obj.name);
            obj.worldX = x;
            obj.worldY = y;
            return true;
        }
        else{
            System.err.println("Object " + obj.name + " cannot be placed at (" + col + ", " + row + ") - out of map bounds.");
            return false;
        }
    }

    /**
     * Adds an object to a random position on the map.
     * The object's worldX and worldY are set based on a random row and column.
     *
     * @param obj - The object to be added.
     * @return true if the object was added successfully, false if out of bounds.
     */
    public boolean add(Object obj) {
        int[] dims = this.tm.getMapDimensions();
        int maxRow = dims[0];
        int maxCol = dims[1];
        int col = (int) (Math.random()*(maxCol-1));
        int row = (int) (Math.random()*(maxRow-1));
        return add(obj, col, row);
    }

    public void remove(Object obj) {
        nameToObject.remove(objectToName.remove(obj));
    }

    public void remove(String name) {
       objectToName.remove(nameToObject.remove(name));
    }

    public Object get(String name) {
        return nameToObject.get(name);
    }

    public Map<String, Object> getObjects() {
        return nameToObject;
    }

    public void update() {
        for (Object obj : nameToObject.values()) {
            obj.update();
        }
    }

    public void draw(Graphics2D g2) {
        for (Object obj : nameToObject.values()) {
            obj.draw(g2, gp);
        }
    }
}
