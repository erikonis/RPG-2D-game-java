package game.entities;

import java.awt.*;

import game.constants.EntitiesConstants;
import game.constants.GameConstants;
import gui.view.GamePanel;

import static game.constants.GameConstants.TILE_SIZE;

public class Human extends Entity {

	protected final static int DEFAULT_SPEED = EntitiesConstants.DEFAULT_HUMAN_SPEED;
	protected final static int SPRITE_WIDTH = EntitiesConstants.HUMAN_SPRITE_WIDTH;
	protected final static int SPRITE_HEIGHT = EntitiesConstants.HUMAN_SPRITE_HEIGHT;
	protected final static int SPACINGX = EntitiesConstants.HUMAN_SPRITE_SPACINGX;
	protected final static int SPACINGY = EntitiesConstants.HUMAN_SPRITE_SPACINGY;
	protected final static int RENDER_WIDTH = EntitiesConstants.HUMAN_RENDER_WIDTH;
	protected final static int RENDER_HEIGHT = EntitiesConstants.HUMAN_RENDER_HEIGHT;
	protected final static int FRAMES_PER_SPRITE = EntitiesConstants.HUMAN_FRAMES_PER_SPRITE;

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
}
