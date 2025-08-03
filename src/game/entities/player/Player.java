package game.entities.player;

import java.awt.Color;
import java.awt.Graphics2D;

import game.constants.Direction;
import game.constants.EntitiesConstants;
import game.constants.GameConstants;
import game.entities.Human;
import game.entities.Playable;
import gui.control.KeyHandler;
import gui.view.GamePanel;

public class Player extends Human implements Playable {

	public String name = "Player";
	KeyHandler keyH;

	public final int screenX, screenY;

	//CONSTRUCTORS
	/** Debug Player constructor.
	 * @param gp - GamePanel, on which the entity will render itself
	 * @param keyH - KeyHandler (i.e. controls)
	 * @param x - X coordinate of the entity
	 * @param y - Y coordinate of the entity
	 */
	public Player(GamePanel gp, KeyHandler keyH, int x, int y) {
		super(gp, x, y);
		this.keyH = keyH;
		screenX = gp.screenWidth/2 - GameConstants.TILE_SIZE/2;
		screenY = gp.screenHeight/2 - GameConstants.TILE_SIZE;
	}
	
	/**
	 * @param gp - GamePanel, on which the entity will render itself
	 * @param keyH - KeyHandler (i.e. controls)
	 * @param x - X coordinate of the entity
	 * @param y - Y coordinate of the entity
	 * @param SpriteSheets - an array of Strings, with relative paths to animations. Expecting 4x6 sprites per sheet.
	 * Current order: IDLE, MOVEMENT
	 * Expected 24 sprites, 6 sprites per direction in this order:<br>
	 * 1) Right<br>
	 * 2) Up<br>
	 * 3) Left<br>
	 * 4) Down<br>
	 */
	public Player(GamePanel gp, KeyHandler keyH, int x, int y, String[] SpriteSheets) {
		super(gp, x, y, SpriteSheets);
		this.keyH = keyH;
		screenX = gp.screenWidth/2 - GameConstants.TILE_SIZE/2;
		screenY = gp.screenHeight/2 - GameConstants.TILE_SIZE;
	}

	@Override
	public int getScreenX() {
		return screenX;
	}

	@Override
	public int getScreenY() {
		return screenY;
	}

	//DEFAULT METHODS:
	@Override
	public void resetValues() {
		super.resetValues();
	}

	//GRAPHICS UTILITY METHODS
	@Override
	public void update() {
		
		setSpriteChange(true); //for idle
		
		//UP logic
		if(keyH.upPressed) {	//Go up
			if (keyH.leftPressed) {	//UP LEFT
				moveUpLeft();
			}
			else if (keyH.rightPressed) {	//Up right
				moveUpRight();
			}
			else {
				moveUp();
			}
		} 
		//DOWN logic
		else if (keyH.downPressed) {
			
			if (keyH.leftPressed) {		//DOWN LEFT
				moveDownLeft();
			}
			else if (keyH.rightPressed) {	//DOWN RIGHT
				moveDownRight();
			}
			else {
				moveDown();
			}
		}
		else if (keyH.leftPressed) {	//Go left
			moveLeft();
		}
		else if (keyH.rightPressed) {	//Go right
			moveRight();
		}
		else	{	//idle
			stop();
		}
	}

	@Override
	public void draw(Graphics2D g2) {
		g2.drawImage(getCurrentSprite(FRAMES_PER_SPRITE), screenX, screenY, RENDER_WIDTH,
				RENDER_HEIGHT, null);
	}

	public void setName(String name) {
		this.name = name;
	}
}
