package game.map;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import game.constants.GameConstants;
import gui.view.GamePanel;

public class TileManager {
	
	GamePanel gp;
	Tile[] tiles;
	Prop[] props;
	public ArrayList<ArrayList<Tile>> map = new ArrayList<>();
	boolean error;
	
	/**
	 * @param gp - gamePanel to render graphics onto.
	 */
	public TileManager(GamePanel gp) {
		this.gp = gp;
		this.tiles = new Tile[GameConstants.TILE_TYPES];
		getTileSprites();
		loadMap(GameConstants.DEFAULT_MAP_PATH);
	}
	
	private void getTileSprites() {
		
		try {
			tiles[0] = new Tile();
			tiles[0].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/grass.png"));
			
			tiles[1] = new Tile();
			tiles[1].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/sand.png"));
			
			tiles[2] = new Tile();
			tiles[2].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/water.png"));
			tiles[2].collision = true; // We can't enter water, so it has collision
			
			tiles[3] = new Tile();
			tiles[3].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/stone.png"));
			tiles[3].collision = true; // Stone tile is solid, so it has collision

			tiles[4] = new Tile();
			tiles[4].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/mini-tree.png"));
			tiles[4].collision = true; // Mini tree tile is solid, so it has collision

			tiles[5] = new Tile();
			tiles[5].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/earth.png"));

			tiles[6] = new Tile();
			tiles[6].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/grass2.png"));

			tiles[7] = new Tile();
			tiles[7].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/road.png"));

			tiles[8] = new Tile();
			tiles[8].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/floor.png"));

			tiles[9] = new Tile();
			tiles[9].image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/tiles/table.png"));
			tiles[9].collision = true; // Table tile is solid, so it has collision

		}
		catch(Exception e){
			System.err.println("Error reading Tile PNG images from /resources.textures/tiles!");
			System.err.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
		
	}

	private void getPropsSprites() {

		try {

		}
		catch(Exception e){
			System.err.println("Error reading Prop PNG images!");
			System.err.println("Error: " + e.getMessage());
			e.printStackTrace();
		}

	}
	
	public void loadMap(String path) {

		try (
				BufferedReader br = new BufferedReader(new InputStreamReader(getClass().getResourceAsStream(path)))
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
							int tileIndex = Integer.parseInt(trimmedToken);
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
		}
		catch (Exception e) {
			System.err.println("Something unexpected happened! Maybe corrupted map data!\n"
					+ "Error: " + e.getMessage());
			e.printStackTrace();
			this.error = true;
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
				if( tileX > gp.player.getWorldX() - gp.player.getScreenX() - GameConstants.TILE_SIZE
				&& tileX < gp.player.getWorldX() + gp.player.getScreenX() + GameConstants.TILE_SIZE
						&& tileY > gp.player.getWorldY() - gp.player.getScreenY() - GameConstants.TILE_SIZE
				&& tileY < gp.player.getWorldY() + gp.player.getScreenY() + GameConstants.TILE_SIZE*2
				) {
					if (!error) {
						g2.drawImage(this.map.get(row).get(col).image, renderX, renderY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE, null);
					} else {
						g2.drawImage(this.tiles[0].image, renderX, renderY, GameConstants.TILE_SIZE, GameConstants.TILE_SIZE, null);
					}
				}
			}
		}
	}
	
}
