package game.objects;

import game.constants.MapConstants;
import game.constants.ObjectConstants;
import game.map.MapManager;
import game.map.Tile;
import game.objects.objects.OBJ_Door;
import game.objects.objects.OBJ_Key;
import gui.view.GamePanel;

import java.awt.*;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static game.constants.GameConstants.TILE_SIZE;

public class ObjectManager {
    GamePanel gp;
    MapManager mapM;
    Map<String, ArrayList<SuperObject>> nameToObject = new HashMap<>();
    Map<SuperObject, String> objectToName = new HashMap<>();

    ArrayList<SuperObject> recycler = new ArrayList<>();

    public ObjectManager(GamePanel gamePanel, MapManager mapManager) {
        this.gp = gamePanel;
        this.mapM = mapManager;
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
    public boolean add(SuperObject obj, int row, int col) {
        int x = col * TILE_SIZE;
        int y = row * TILE_SIZE;

        if (this.mapM.inMap(x, y)) {


            if (nameToObject.get(obj.name) == null) {
                nameToObject.put(obj.name, new ArrayList<>());
            }
            nameToObject.get(obj.name).add(obj);

            objectToName.put(obj, obj.name);
            obj.setCoords(x, y);
            obj.setOnRemove(this::markForRemoval); // Set the removal action for the object
            return true;
        } else {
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
    public boolean add(SuperObject obj) {
        int[] dims = this.mapM.getMapDimensions();
        int maxRow = dims[0];
        int maxCol = dims[1];
        int col = (int) (Math.random() * (maxCol - 1));
        int row = (int) (Math.random() * (maxRow - 1));
        return add(obj, row, col);
    }

    public void remove(SuperObject obj) {
        nameToObject.get(objectToName.remove(obj)).remove(obj);
    }

    public void markForRemoval(SuperObject obj) {
        if (!recycler.contains(obj)) {
            recycler.add(obj);
        }
    }

    public void recycle() {
        for (SuperObject obj : recycler) {
            remove(obj);
        }
        recycler.clear();
    }

    public Map<SuperObject, String> getObjects() {
        return objectToName;
    }

    public void update() {
        for (SuperObject obj : objectToName.keySet()) {
            obj.update();
        }
    }

    public void draw(Graphics2D g2) {
        for (SuperObject obj : objectToName.keySet()) {
            obj.draw(g2, gp);
        }
    }

    /**
     * Method takes ObjectConstans value as argument and returns a corresponding object to that value with default values.
     *
     * @param obj - ObjectConstant value.
     */
    public SuperObject createObjectFromConstant(ObjectConstants obj) {
        switch (obj) {
            case NOTHING:
            case DIAMOND:
            case BOOTS:
            case COIN_BRONZE:
                return null;
            case DOOR:
                return new OBJ_Door("Wooden Door", "door");
            case DOOR_IRON:
            case DOOR_IRON_OPEN:
                return null;
            case DOOR_OPEN:
                OBJ_Door door = new OBJ_Door("Wooden Door", "door");
                door.toggleLock();
                door.toggleOpen();
                return door;
            case KEY:
                return new OBJ_Key("Wooden Door Key", "door");
            case LANTERN:
            case SHIELD_BLUE:
            case SHIELD_WOOD:
            case SWORD:
            case TENT:
                return null;
        }
        return null;
    }

    /**
     * Method checks the current map type and loads objects from this map.
     */
    public void loadObjectsFromMap() {

        MapConstants map = this.mapM.mapType;

        ObjectConstants[] objConst = new ObjectConstants[ObjectConstants.values().length];

        for (ObjectConstants o : ObjectConstants.values()) {
            objConst[o.getIndex() + 1] = o;
        }

        try (
                BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(map.getObjDir()))))
        ) {

            String line;
            int row = 0, col = 0;

            while ((line = br.readLine()) != null) {

                String[] tokens = line.split(",");

                // Iterate through the tokens and parse them to integers
                for (String token : tokens) {

                    // Trim whitespace in case there's "1, 2, 3" instead of "1,2,3"
                    String trimmedToken = token.trim();

                    if (!trimmedToken.isEmpty()) { // Handle potential empty tokens if line ends with a comma
                        try {
                            int tileIndex = Integer.parseInt(trimmedToken) + 1;
                            SuperObject obj = this.createObjectFromConstant(objConst[tileIndex]);

                            if (obj != null) {
                                this.add(obj, row, col);
                            }
                        } catch (NumberFormatException e) {
                            // Handle cases where a token is not a valid integer
                            System.err.println("Warning: Invalid number format in line: " + line + ", token: " + trimmedToken);
                        }
                    }
                    col++;
                }
                col = 0;
                row++;
            }

        } catch (FileNotFoundException e) {
            System.err.println("No such file has been found!\n Can't read objects! File path: " + map.getObjDir());
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Something failed when reading objects! Path: " + map.getObjDir());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Something unexpected happened! Maybe corrupted map objects data!\n"
                    + "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
