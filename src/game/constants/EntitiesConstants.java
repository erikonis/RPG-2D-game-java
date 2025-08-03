package game.constants;

public class EntitiesConstants {

	//ENTITIES DEFAULTS:
	public static final int SPAWN_X = (int)(GameConstants.MAX_SCREEN_COLS * GameConstants.TILE_SIZE/2)-
			(GameConstants.TILE_SIZE/2);
	public static final int SPAWN_Y = (int)(GameConstants.MAX_SCREEN_ROWS * GameConstants.TILE_SIZE/2)-
			(GameConstants.TILE_SIZE/2);
	public static final Action DEFAULT_ACTION = Action.IDLE;
	public static final Direction DEFAULT_DIRECTION = Direction.DOWN;

	//HUMAN DEFAULTS:
	public static final int DEFAULT_HUMAN_SPEED = 4;
	public static final int HUMAN_INVENTORY_SIZE = 20; //Default inventory size for humans
	
	//Sprites
	public static final int SPRITE_WIDTH = 16;
	public static final int SPRITE_HEIGHT = 32;
	public static final int SPRITE_SPACINGX = 0;
	public static final int SPRITE_SPACINGY = 0;
	public static final String DEBUG_MOVEMENT_SPRITESHEET_RELATIVE_PATH = "/resources/textures/debug-movement-spritesheet.png";
	public static final String DEBUG_IDLE_SPRITESHEET_RELATIVE_PATH= "/resources/textures/debug-idle-spritesheet.png";
	
	//ENTITIES Sprites
	public static final int SPRITES_PER_DIRECTION = 6; //6 sprites per direction
	
	//HUMAN Sprites
	public static final int HUMAN_SPRITE_WIDTH = 16;
	public static final int HUMAN_SPRITE_HEIGHT = 32;
	public static final int HUMAN_SPRITE_SPACINGX = 0;
	public static final int HUMAN_SPRITE_SPACINGY = 0;
	public static final int HUMAN_RENDER_WIDTH = HUMAN_SPRITE_WIDTH * GameConstants.SCALE;
	public static final int HUMAN_RENDER_HEIGHT = HUMAN_SPRITE_HEIGHT * GameConstants.SCALE;
	public static final int HUMAN_FRAMES_PER_SPRITE = 5;

	//Offsets
	public static final int MOVEMENT_RIGHT_OFFSET = 0;
	public static final int MOVEMENT_UP_OFFSET = 6;
	public static final int MOVEMENT_LEFT_OFFSET = 12;
	public static final int MOVEMENT_DOWN_OFFSET = 18;
	public static final int IDLE_RIGHT_OFFSET = 0;
	public static final int IDLE_UP_OFFSET = 6;
	public static final int IDLE_LEFT_OFFSET = 12;
	public static final int IDLE_DOWN_OFFSET = 18;

}
