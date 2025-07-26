package game.constants;

public class GameConstants {
	
	//SCREEN SETTINGS
	public static final int originalTileSize = 16; // 16x16 pixels tiles
	public static final int SCALE = 3;
	public static final int TILE_SIZE = originalTileSize*SCALE;
	public static final int MAX_SCREEN_COLS = 32;
	public static final int MAX_SCREEN_ROWS = 16;
	public static final String DEFAULT_MAP_PATH = "/resources/maps/map0.csv";
	public static final String DEFAULT_MAP_PROP_PATH = "/resources/maps/map0_props.csv";

	
	//FPS
	public static final int FPS = 60;
	
	public static final int TILE_TYPES = 15;
	public static final int PROP_TYPES = 15;
}
