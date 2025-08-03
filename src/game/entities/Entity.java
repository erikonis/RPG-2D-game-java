package game.entities;

import java.awt.Rectangle;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import game.constants.Action;
import game.constants.Direction;
import game.constants.EntitiesConstants;
import game.logic.CollisionChecker;
import game.sprites.BufferedImageLoader;
import game.sprites.SpriteSheet;
import gui.view.GamePanel;

import static game.constants.EntitiesConstants.SPAWN_X;
import static game.constants.EntitiesConstants.SPAWN_Y;

public abstract class Entity {

	public String name = "Entity";
	protected Direction direction = Direction.DOWN;
	protected Action action = Action.IDLE; //Action of the entity, e.g. IDLE, MOVEMENT
	protected int speed; // in pixels per frame
	protected int diagonalAxisSpeed;
	protected int worldX = SPAWN_X, worldY = SPAWN_Y;
	protected GamePanel gp;
	
	protected List<BufferedImage> movementSprites = new ArrayList<>();
	protected List<BufferedImage> idleSprites = new ArrayList<>();

	private Action previousAction = Action.IDLE; //used to track which action we had previously
	private Direction previousDirection = Direction.NONE; //used to track which direction we had previously
	private int directionCounter = 0; //used to track which track out of 6 to show now
	private int frameCounter = 1;
	private BufferedImage previousSprite;
	private boolean spriteChange; //Control when sprite changes

	//Collisions:
	public Rectangle solidArea;
	public boolean collisionRight, collisionLeft, collisionUp, collisionDown; //Collision flag, used to check if entity can move
	public boolean noClip = false; //No clip flag, used to specify whether the entity can pass solid areas or not.

	/**Constructs debugging entity.
	 * 
	 * 
	 * @param gp - GamePanel, on which the entity will render itself
	 * @param speed - speed of the entity
	 * @param worldX - X coordinate of the entity
	 * @param worldY - Y coordinate of the entity
	 */
	public Entity(GamePanel gp, int speed, int worldX, int worldY) {
		this(gp, speed, worldX, worldY, new String[]{EntitiesConstants.DEBUG_IDLE_SPRITESHEET_RELATIVE_PATH,
						EntitiesConstants.DEBUG_MOVEMENT_SPRITESHEET_RELATIVE_PATH}, EntitiesConstants.SPRITE_WIDTH,
				EntitiesConstants.SPRITE_HEIGHT, EntitiesConstants.SPRITE_SPACINGX, EntitiesConstants.SPRITE_SPACINGY);
		System.err.println("DEBUG ENTITY CREATED.");
	}
	
	/**
	 * @param gp - GamePanel, on which the entity will render itself
	 * @param speed - speed of the entity
	 * @param worldX - X coordinate of the entity
	 * @param worldY - Y coordinate of the entity
	 * @param SpriteSheets - an array of Strings, with relative paths to animations. Expecting 4x6 sprites per sheet.
	 * Current order: IDLE, MOVEMENT
	 * @param width - sprite width
	 * @param height - sprite height
	 * @param spacingX - sprite spacing in X axis
	 * @param spacingY - sprite spacing in Y axis
	 */
	public Entity(GamePanel gp, int speed, int worldX, int worldY, String[] SpriteSheets, int width, int height, int spacingX,
				  int spacingY) {
		this.setSpeed(speed);
		this.setCoordinates(worldX, worldY);
		this.gp = gp;

		if (worldX == 0 && worldY == 0) {
			resetValues();
		}

		
		loadIdleSprites(SpriteSheets[0], width, height, spacingX, spacingY);
		loadMovementSprites(SpriteSheets[1], width, height, spacingX, spacingY);
		
		//TODO: Change to idle sprites
		previousSprite = idleSprites.getFirst();
	}

	/**Initializes solid area for the entity.
	 *
	 * Solid area is used to check collisions with other entities and tiles.
	 *
	 * @param x - X coordinate of the solid area
	 * @param y - Y coordinate of the solid area
	 * @param width - Width of the solid area
	 * @param height - Height of the solid area
	 */
	protected void initiateSolidArea(int x, int y, int width, int height) {
		this.solidArea = new Rectangle();
		this.solidArea.x = x;
		this.solidArea.y = y;
		this.solidArea.width = width;
		this.solidArea.height = height;
	}

	//DEFAULT VALUES:
	/**Resets entity values to default.
	 *
	 * Default values are:
	 * 1) X coordinate - SPAWN_X
	 * 2) Y coordinate - SPAWN_Y
	 * 3) Direction - DOWN
	 * 4) Action - IDLE
	 * 5) Direction counter - 0
	 * 6) Frame counter - 1
	 */
	public void resetValues(){
		this.worldX = SPAWN_X;
		this.worldY = SPAWN_Y;
		this.direction = EntitiesConstants.DEFAULT_DIRECTION;
		this.action = EntitiesConstants.DEFAULT_ACTION;
		this.directionCounter = 0;
		this.frameCounter = 1;
	}

	//LOADERS:
	/**Loads movement sprites for the entity from the SpriteSheet. 6 sprites and 4 sides (up, down, left, right)
	 *  are expected, meaning that the SpriteSheet should contain 24 sprites.
	 *  
	 *  Expected order is:
	 *  1) Right sprites (6x)
	 *  2) Up sprites (6x)
	 *  3) Left sprites (6x)
	 *  4) Down sprites (6x)
	 *  
	 * @param path - relative path to the SpriteSheet
	 * @param width - sprite width
	 * @param height - sprite height
	 * @param spacingX -sprite spacing in X axis
	 * @param spacingY -sprite spacing inY axis
	 */
	public void loadMovementSprites(String path, int width, int height, int spacingX, int spacingY) {
		BufferedImageLoader loader = new BufferedImageLoader();
		try {
			SpriteSheet sheet = new SpriteSheet(loader.loadImage(path), width, height, spacingX, spacingY);
			List<BufferedImage> sprites = sheet.getSprites();
            this.movementSprites.addAll(sprites);
			
		} catch (IOException e) {
			System.err.println("Failed to load sprites from spritesheet. Relative directory: " + path);
			e.printStackTrace();
		}
	}

	/**Loads idle sprites for the entity from the SpriteSheet. 6 sprites and 4 sides (up, down, left, right)
	 *  are expected, meaning that the SpriteSheet should contain 24 sprites.
	 *
	 *  Expected order is:
	 *  1) Right sprites (6x)
	 *  2) Up sprites (6x)
	 *  3) Left sprites (6x)
	 *  4) Down sprites (6x)
	 *
	 * @param path - relative path to the SpriteSheet
	 * @param width - sprite width
	 * @param height - sprite height
	 * @param spacingX -sprite spacing in X axis
	 * @param spacingY -sprite spacing inY axis
	 */
	public void loadIdleSprites(String path, int width, int height, int spacingX, int spacingY) {
		BufferedImageLoader loader = new BufferedImageLoader();
		try {
			SpriteSheet sheet = new SpriteSheet(loader.loadImage(path), width, height, spacingX, spacingY);
			List<BufferedImage> sprites = sheet.getSprites();
			this.idleSprites.addAll(sprites);

		} catch (IOException e) {
			System.err.println("Failed to load sprites from spritesheet. Relative directory: " + path);
			e.printStackTrace();
		}
		catch (IllegalArgumentException e) {
			System.err.println("Failed to load sprites from spritesheet. Relative directory: " + path);
			System.err.println("Check if the file exists!");
			e.printStackTrace();
		}
	}

	/**
	 * @return integer, indicating change of object position in pixels per frame.
	 */
	public int getSpeed() {
		return speed;
	}

	/**
	 * @param speed in pixels, indicating how many pixels per frame should be updated upon movement.
	 */
	public void setSpeed(int speed) {
		this.speed = speed;
		this.diagonalAxisSpeed = (int) Math.round(Math.sqrt(((double) (speed * speed) /2)));
	}

	public int getDiagonalAxisSpeed() {
		return diagonalAxisSpeed;
	}

	public int getWorldX() {
		return worldX;
	}
	
	public int getWorldY() {
		return worldY;
	}

	public void setCoordinates(int x, int y) {
		this.worldX = x;
		this.worldY = y;
	}

	public Direction getDirection() {
		return direction;
	}

	public void setDirection(Direction direction) {
		this.direction = direction;
	}

	public void setAction(Action action) {this.action = action;}
	
	public boolean isSpriteChange() {
		return spriteChange;
	}

	public void setSpriteChange(boolean spriteChange) {
		this.spriteChange = spriteChange;
	}
	
	//MOVEMENTS:
	public void moveUp() {

		setDirection(Direction.UP);

		if (this.collisionUp) {
			stop();
			return;
		}

		this.worldY -= speed;
		setAction(Action.MOVEMENT);
	}
	
	public void moveDown() {

		setDirection(Direction.DOWN);

		if (this.collisionDown) {
			stop();
			return;
		}

		this.worldY += speed;
		setAction(Action.MOVEMENT);
	}
	
	public void moveLeft() {

		setDirection(Direction.LEFT);

		if (this.collisionLeft) {
			stop();
			return;
		}

		this.worldX -= speed;
		setAction(Action.MOVEMENT);
	}
	
	public void moveRight() {

		setDirection(Direction.RIGHT);

		if (this.collisionRight) {
			stop();
			return;
		}

		this.worldX += speed;
		setAction(Action.MOVEMENT);
	}
	
	public void moveUpLeft() {

		setDirection(Direction.UP_LEFT);

		if (this.collisionUp && this.collisionLeft) {
			stop();
			return;
		}
		else if (this.collisionUp) {
			this.worldX -= diagonalAxisSpeed;
		}
		else if (this.collisionLeft) {
			this.worldY -= diagonalAxisSpeed;
		}
		else {
			this.worldX -= diagonalAxisSpeed;
			this.worldY -= diagonalAxisSpeed;
		}
		setAction(Action.MOVEMENT);
	}
	
	public void moveUpRight() {

		setDirection(Direction.UP_RIGHT);

		if (this.collisionUp && this.collisionRight) {
			stop();
			return;
		}
		else if (this.collisionUp) {
			this.worldX += diagonalAxisSpeed;
		}
		else if (this.collisionRight) {
			this.worldY -= diagonalAxisSpeed;
		}
		else {
			this.worldX += diagonalAxisSpeed;
			this.worldY -= diagonalAxisSpeed;
		}
		setAction(Action.MOVEMENT);
	}
	
	public void moveDownLeft() {

		setDirection(Direction.DOWN_LEFT);

		if (this.collisionDown && this.collisionLeft) {
			stop();
			return;
		}
		else if (this.collisionDown) {
			this.worldX -= diagonalAxisSpeed;
		}
		else if (this.collisionLeft) {
			this.worldY += diagonalAxisSpeed;
		}
		else {
			this.worldX -= diagonalAxisSpeed;
			this.worldY += diagonalAxisSpeed;
		}
		setAction(Action.MOVEMENT);
	}
	
	public void moveDownRight() {

		setDirection(Direction.DOWN_RIGHT);

		if (this.collisionDown && this.collisionRight) {
			stop();
			return;
		}
		else if (this.collisionDown) {
			this.worldX += diagonalAxisSpeed;
		}
		else if (this.collisionRight) {
			this.worldY += diagonalAxisSpeed;
		}
		else {
			this.worldX += diagonalAxisSpeed;
			this.worldY += diagonalAxisSpeed;
		}
		setAction(Action.MOVEMENT);
	}

	public void stop(){
		setAction(Action.IDLE);
	}

	//SPRITE RESOLUTION:
	/**
	 * @param frames - number of frames. Sprite changes every this amount of frames.
	 * @return an image (sprite) which should be rendered at the current frame.
	 */
	protected BufferedImage getCurrentSprite(int frames) {
		
		if(frameCounter > frames-1 && isSpriteChange()) {
			frameCounter = 0;

			if (this.previousAction != this.action){
				
				this.previousAction = this.action;
				this.directionCounter = 0;
				this.previousDirection = this.direction;
				this.previousSprite = getSprite(this.action, this.direction, this.directionCounter);
				return this.previousSprite;
			}
			
			
			//HANDLING COUNTERS FOR THE SPRITES.
			
			// FIRST CHECK CONDITION IS FOR THE EDGE CASES OF DIAGONAL MOVEMENT and setting flag if found.
			boolean diagonal_movement_flag = false;
			if ((this.direction == Direction.UP_RIGHT || this.direction == Direction.DOWN_RIGHT)
					&& this.previousDirection == Direction.RIGHT || 
					(this.direction == Direction.UP_LEFT || this.direction == Direction.DOWN_LEFT)
					&& this.previousDirection == Direction.LEFT) {
				diagonal_movement_flag = true;
			}
			
			
			// Then we check how many sprites we have seen so far. Resetting if exceeded limit.
			// Else we set counter to later see the following sprite.
			
			if (this.directionCounter >= (EntitiesConstants.SPRITES_PER_DIRECTION-1) ||
					this.direction != this.previousDirection && !diagonal_movement_flag) {
				this.directionCounter = 0;
			}
			else {
				this.directionCounter++;
			}
			
			switch(this.direction) {
				case Direction.UP:

					this.previousDirection = Direction.UP;
					this.previousSprite = getSprite(this.action, previousDirection,
							this.directionCounter);
					
					return previousSprite;
				
				case Direction.DOWN:

					this.previousDirection = Direction.DOWN;
					this.previousSprite = getSprite(this.action, previousDirection,
							this.directionCounter);

					return previousSprite;

				case Direction.UP_RIGHT:
				case Direction.DOWN_RIGHT:
				case Direction.RIGHT:

					this.previousDirection = Direction.RIGHT;
					this.previousSprite = getSprite(this.action, previousDirection,
							this.directionCounter);

					return previousSprite;

				case Direction.UP_LEFT:
				case Direction.DOWN_LEFT:
				case Direction.LEFT:

					this.previousDirection = Direction.LEFT;
					this.previousSprite = getSprite(this.action, previousDirection,
							this.directionCounter);

					return previousSprite;

				default:
					return previousSprite;
			}
		}
		else {
			frameCounter++;
			return previousSprite;
		}
	}

	/**
	 * Returns the sprite for the current action and direction.
	 * @param action - Action of the entity, e.g. IDLE, MOVEMENT
	 * @param direction - Direction of the entity, e.g. UP, DOWN, LEFT, RIGHT
	 * @param offset - Offset to be added to the sprite index
	 * @return BufferedImage representing the sprite for the current action and direction
	 */
	protected BufferedImage getSprite(Action action, Direction direction, int offset){
		
		if(offset > 5 ) {
			System.err.println("UNEXPECTED OFFSET! TOO LARGE! Offset: " + offset);
		}
		
		if(action == Action.MOVEMENT) {
			switch(direction) {
				case UP:
					return movementSprites.get(EntitiesConstants.MOVEMENT_UP_OFFSET + offset);
				case DOWN:
					return movementSprites.get(EntitiesConstants.MOVEMENT_DOWN_OFFSET + offset);
				case UP_LEFT:
				case DOWN_LEFT:
				case LEFT:
					return movementSprites.get(EntitiesConstants.MOVEMENT_LEFT_OFFSET + offset);
				case UP_RIGHT:
				case DOWN_RIGHT:
				case RIGHT:
					return movementSprites.get(EntitiesConstants.MOVEMENT_RIGHT_OFFSET + offset);
				default:
					return null;
			}
		}
		else if(action == Action.IDLE) {
			switch(direction) {
				case UP:
					return idleSprites.get(EntitiesConstants.IDLE_UP_OFFSET + offset);
				case DOWN:
					return idleSprites.get(EntitiesConstants.IDLE_DOWN_OFFSET + offset);
				case UP_LEFT:
				case DOWN_LEFT:
				case LEFT:
					return idleSprites.get(EntitiesConstants.IDLE_LEFT_OFFSET + offset);
				case UP_RIGHT:
				case DOWN_RIGHT:
				case RIGHT:
					return idleSprites.get(EntitiesConstants.IDLE_RIGHT_OFFSET + offset);
				default:
					return null;
			}
		}
		else {
			return null;
		}
	}


	//GRAPHICAL UTILITIES METHODS
	public abstract void draw(Graphics2D g2);

	public abstract void update();
}
