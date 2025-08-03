package game.entities;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import game.constants.EntitiesConstants;
import game.objects.Item;
import game.objects.objects.OBJ_Key;
import gui.view.GamePanel;

import static game.constants.GameConstants.TILE_SIZE;

public class Human extends Entity implements Inventory{

	public String name = "Human";
	protected final static int DEFAULT_SPEED = EntitiesConstants.DEFAULT_HUMAN_SPEED;
	protected final static int SPRITE_WIDTH = EntitiesConstants.HUMAN_SPRITE_WIDTH;
	protected final static int SPRITE_HEIGHT = EntitiesConstants.HUMAN_SPRITE_HEIGHT;
	protected final static int SPACINGX = EntitiesConstants.HUMAN_SPRITE_SPACINGX;
	protected final static int SPACINGY = EntitiesConstants.HUMAN_SPRITE_SPACINGY;
	protected final static int RENDER_WIDTH = EntitiesConstants.HUMAN_RENDER_WIDTH;
	protected final static int RENDER_HEIGHT = EntitiesConstants.HUMAN_RENDER_HEIGHT;
	protected final static int FRAMES_PER_SPRITE = EntitiesConstants.HUMAN_FRAMES_PER_SPRITE;

	ArrayList<Item> inventory = new ArrayList<>();
	Map<String, OBJ_Key> keys = new HashMap<>();
	Map<String, ArrayList<OBJ_Key>> keyDoorIDs = new HashMap<>();
	protected int inventorySize = EntitiesConstants.HUMAN_INVENTORY_SIZE;

	//CONSTRUCTORS

	/**
	 * Debug human constructor
	 *
	 * @param gp - GamePanel, on which the entity will render itself
	 * @param x  - X coordinate of the entity
	 * @param y  - Y coordinate of the entity
	 */
	public Human(GamePanel gp, int x, int y) {
		super(gp, DEFAULT_SPEED, x, y);
		initiateSolidArea(TILE_SIZE/4, TILE_SIZE/3 + TILE_SIZE, TILE_SIZE/2, TILE_SIZE*2/3);;
	}

	/**
	 * @param gp           - GamePanel, on which the entity will render itself
	 * @param x            - X coordinate of the entity
	 * @param y            - Y coordinate of the entity
	 * @param SpriteSheets - an array of Strings, with relative paths to animations. Expecting 4x6 sprites per sheet.
	 *                     Current order: IDLE, MOVEMENT
	 */
	public Human(GamePanel gp, int x, int y, String[] SpriteSheets) {
		super(gp, DEFAULT_SPEED, x, y, SpriteSheets, SPRITE_WIDTH,
				SPRITE_HEIGHT, SPACINGX, SPACINGY);
		initiateSolidArea(TILE_SIZE/4, TILE_SIZE/2 + TILE_SIZE, TILE_SIZE/2, TILE_SIZE*2/3 - TILE_SIZE/4);
	}

	//DEFAULT VALUES
	public void resetValues() {
		super.resetValues();
		this.speed = DEFAULT_SPEED;
	}

	//GRAPHICS UTILITY METHODS
	@Override
	public void draw(Graphics2D g2) {

		g2.drawImage(getCurrentSprite(FRAMES_PER_SPRITE), worldX, worldY, RENDER_WIDTH,
				RENDER_HEIGHT, null);
	}

	@Override
	public void update() {
		setSpriteChange(true); //for idle
	}

	//INVENTORY METHODS
	@Override
	public boolean addItem(Item item){
		if(item == null) return false;

		if (inventory.size() < inventorySize) {
			return inventory.add(item);
		}
		else {
			System.err.println("Inventory is full! Cannot add item: " + item.getName());
			return false;
		}
	}

	@Override
	public boolean removeItem(Item item) {
		if (item == null) return false;
		if (inventory.contains(item)) {
			return inventory.remove(item);
		} else {
			System.err.println("Item not found in inventory: " + item.getName());
			return false;
		}
	}

	@Override
	public boolean hasItem(Item item) {
		if (item == null) return false;
		return inventory.contains(item);
	}

	@Override
	public ArrayList<Item> getItems() {
		return this.inventory;
	}

	@Override
	public boolean addKey(OBJ_Key key) {
		if (key == null) return false;
		this.keys.put(key.getName(), key);

		if (!this.keyDoorIDs.containsKey(key.getDoorID())) {
			this.keyDoorIDs.put(key.getDoorID(), new ArrayList<>());
		}
		this.keyDoorIDs.get(key.getDoorID()).add(key);
		return true;
	}

	@Override
	public boolean removeKey(OBJ_Key key) {
		if (key == null) return false;
		if (this.keys.containsValue(key) && this.keys.containsKey(key.getName()) &&
				this.keys.get(key.getName()) == key){
			this.keys.remove(key.getName());
			this.keyDoorIDs.get(key.getDoorID()).remove(key);
			if( this.keyDoorIDs.get(key.getDoorID()).isEmpty()) {
				this.keyDoorIDs.remove(key.getDoorID());
			}
			return true;
		}
		System.err.println("Key not found in inventory: " + key.getName());
		return false;
	}

	@Override
	public boolean hasKey(OBJ_Key key) {
		return this.keys.containsValue(key);
	}

	@Override
	public OBJ_Key getKey(String ID) {
		return this.keys.get(ID);
	}

	@Override
	public Map<String, OBJ_Key> getKeys() {
		return this.keys;
	}

	@Override
	public boolean canUnlock(String doorID) {
		return this.keyDoorIDs.containsKey(doorID) && !this.keyDoorIDs.get(doorID).isEmpty();
	}
}
