package game.map;

import game.constants.GameConstants;
import game.constants.PropConstants;
import game.constants.TileConstants;
import game.constants.MapConstants;
import gui.view.GamePanel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

public class MapManager {

    GamePanel gp;
    public MapConstants mapType;
    Tile[] tiles;
    Prop[] props;
    public ArrayList<ArrayList<Tile>> map = new ArrayList<>();
    public ArrayList<ArrayList<Prop>> propsMap = new ArrayList<>();
    boolean error;

    /**
     * @param gp      - gamePanel to render graphics onto.
     * @param mapType - map type to load.
     */
    public MapManager(GamePanel gp, MapConstants mapType) {
        this.gp = gp;
        this.tiles = new Tile[GameConstants.TILE_TYPES];

        this.mapType = mapType;

        getTileSprites();
        loadMap(mapType.getMapDir());

        this.props = new Prop[GameConstants.PROP_TYPES];
        getPropsSprites();
        loadProps(mapType.getPropDir());
    }

    /**
     * Loads default map.
     *
     * @param gp - gamePanel to render graphics onto.
     */
    public MapManager(GamePanel gp) {
        this(gp, MapConstants.MAP_DEFAULT);
    }

    private void getTileSprites() {
        try {
            for (TileConstants t : TileConstants.values()) {
                int idx = t.getArrayIndex();
                tiles[idx] = new Tile();
                if (t.getDirectory() != null)
                    tiles[idx].image = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(t.getDirectory())));
                tiles[idx].collision = t.getCollision();
            }
        } catch (Exception e) {
            System.err.println("Error reading Tile PNG images from /resources.textures/tiles!");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private void getPropsSprites() {

        try {
            for (PropConstants t : PropConstants.values()) {
                int idx = t.getArrayIndex();
                props[idx] = new Prop();
                if (t.getDirectory() != null)
                    props[idx].image = ImageIO.read(Objects.requireNonNull(getClass().getResourceAsStream(t.getDirectory())));
                props[idx].collision = t.getCollision();
            }
        } catch (Exception e) {
            System.err.println("Error reading Tile PNG images from /resources.textures/props!");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

    }

    /**
     * Checks if the given world coordinates are within the bounds of the map.
     *
     * @param worldX - X coordinate in the world
     * @param worldY - Y coordinate in the world
     * @return true if the coordinates are within the map, false otherwise
     */
    public boolean inMap(int worldX, int worldY) {
        // Check if the coordinates are within the bounds of the map
        return worldX >= 0 && worldY >= 0 && worldX < gp.maxWorldCol * GameConstants.TILE_SIZE && worldY < gp.maxWorldRow * GameConstants.TILE_SIZE;
    }

    /**
     * Returns the dimensions of the map in terms of rows/columns (i.e. tiles).
     *
     * @return an array of two integers, where int[0] is the number of rows and int[1] is the number of columns.
     */
    public int[] getMapDimensions() {
        int[] dimensions = new int[2];
        if (!map.isEmpty()) {
            dimensions[0] = map.size(); // Number of rows
            dimensions[1] = map.getFirst().size(); // Number of columns
        } else {
            dimensions[0] = 0; // No rows
            dimensions[1] = 0; // No columns
        }
        return dimensions;
    }

    public void loadMap(String path) {

        try (
                BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream(path))))
        ) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] tokens = line.split(",");

                ArrayList<Tile> row = new ArrayList<>();

                // Iterate through the tokens and parse them to integers
                for (String token : tokens) {

                    // Trim whitespace in case there's "1, 2, 3" instead of "1,2,3"
                    String trimmedToken = token.trim();

                    if (!trimmedToken.isEmpty()) { // Handle potential empty tokens if line ends with a comma
                        try {
                            int tileIndex = Integer.parseInt(trimmedToken) + 1;
                            row.add(this.tiles[tileIndex]);
                        } catch (NumberFormatException e) {
                            // Handle cases where a token is not a valid integer
                            System.err.println("Warning: Invalid number format in line: " + line + ", token: " + trimmedToken);
                            // You might want to skip this token, throw an exception, or use a default value
                        }
                    }
                }
                this.map.add(row);
            }

            gp.maxWorldRow = this.map.size();
            gp.maxWorldCol = this.map.getFirst().size();

        } catch (FileNotFoundException e) {
            System.err.println("No such file has been found!\n Can't read map! File path: " + path);
            e.printStackTrace();
            this.error = true;
        } catch (IOException e) {
            System.err.println("Something failed when reading map! Path: " + path);
            e.printStackTrace();
            this.error = true;
        } catch (Exception e) {
            System.err.println("Something unexpected happened! Maybe corrupted map data!\n"
                    + "Error: " + e.getMessage());
            e.printStackTrace();
            this.error = true;
        }
    }

    public void loadProps(String path) {
        try (
                BufferedReader br = new BufferedReader(new InputStreamReader(getClass().getResourceAsStream(path)))
        ) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] tokens = line.split(",");

                ArrayList<Prop> row = new ArrayList<>();

                // Iterate through the tokens and parse them to integers
                for (String token : tokens) {

                    // Trim whitespace in case there's "1, 2, 3" instead of "1,2,3"
                    String trimmedToken = token.trim();

                    if (!trimmedToken.isEmpty()) { // Handle potential empty tokens if line ends with a comma
                        try {
                            int propIndex = Integer.parseInt(trimmedToken) + 1;
                            row.add(this.props[propIndex]);
                        } catch (NumberFormatException e) {
                            // Handle cases where a token is not a valid integer
                            System.err.println("Warning: Invalid number format in line: " + line + ", token: " + trimmedToken);
                            // You might want to skip this token, throw an exception, or use a default value
                        }
                    }
                }
                this.propsMap.add(row);
            }

            //DEBUG
//            System.out.println("propsMap: " + this.propsMap);
//            System.out.println("tileMap: " + this.map);
//            System.out.println("tileSet: " + Arrays.toString(tiles));

            gp.maxWorldRow = this.map.size();
            gp.maxWorldCol = this.map.getFirst().size();

        } catch (FileNotFoundException e) {
            System.err.println("No such file has been found!\n Can't read map props! File path: " + path);
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("Something failed when reading map props! Path: " + path);
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Something unexpected happened! Maybe corrupted map props data!\n"
                    + "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {

        for (int row = 0; row < gp.maxWorldRow; row++) {

            for (int col = 0; col < gp.maxWorldCol; col++) {

                int tileX = col * GameConstants.TILE_SIZE;
                int tileY = row * GameConstants.TILE_SIZE;
                int renderX = tileX - gp.player.getWorldX() + gp.player.getScreenX();
                int renderY = tileY - gp.player.getWorldY() + gp.player.getScreenY();


                // Check if the tile is within the player's view
                if (tileX > gp.player.getWorldX() - gp.player.getScreenX() - GameConstants.TILE_SIZE
                        && tileX < gp.player.getWorldX() + gp.player.getScreenX() + GameConstants.TILE_SIZE
                        && tileY > gp.player.getWorldY() - gp.player.getScreenY() - GameConstants.TILE_SIZE
                        && tileY < gp.player.getWorldY() + gp.player.getScreenY() + GameConstants.TILE_SIZE * 2
                ) {
                    //Drawing the tile
                    if (!error) {
                        g2.drawImage(this.map.get(row).get(col).image, renderX, renderY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE, null);
                    } else {
                        g2.drawImage(this.tiles[0].image, renderX, renderY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE, null);
                    }

                    //DEBUGGING
                    if (this.propsMap.get(row) == null || this.propsMap.get(row).get(col) == null) {
                        System.out.println("Accessed row: " + row + ", col: " + col);
                        System.out.println("Object Array: " + this.propsMap);
                        System.out.println("Object Row: " + this.propsMap.get(row));
                        System.out.println("Object Col: " + this.propsMap.get(row).get(col));
                    }

                    //Drawing the prop on the tile
                    if (this.propsMap.get(row).get(col).image != null) {
                        g2.drawImage(this.propsMap.get(row).get(col).image, renderX, renderY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE, null);
                    }
                }
            }
        }
    }

}
