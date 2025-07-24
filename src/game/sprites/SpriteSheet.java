package game.sprites;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class SpriteSheet {
	
	protected BufferedImage spriteSheet;
	private int spriteWidth;
	private int spriteHeight;
	private int spacingX;
	private int spacingY;
	List<BufferedImage> sprites = new ArrayList<>();
	

	public SpriteSheet(BufferedImage image, int spriteWidth, int spriteHeight, int spacingX, int spacingY) {
		this.spriteSheet = image;
		this.spriteWidth = spriteWidth;
		this.spriteHeight = spriteHeight;
		this.spacingX = spacingX;
		this.spacingY = spacingY;
		
		int w = spriteSheet.getWidth();
		int h = spriteSheet.getHeight();
		
		//Constructing sprite array
		if((h+spacingY)%(spriteHeight+spacingY) == 0) {
			if((w+spacingX)%(spriteWidth+spacingX) == 0) {
				int rows = (h+spacingY)/(spriteHeight+spacingY);
				int cols = (w+spacingX)/(spriteWidth+spacingX);
				
				//Sprite coordinates
				int x, y;
				
				for(int i = 0; i < rows; i++) {
					x = 0; 
					y = 0;
					
					for(int j = 0; j < cols; j++) {
						sprites.add(getSprite(x, y, spriteWidth, spriteHeight));
						x += spriteWidth+spacingX;
					}
					y += spriteHeight+spacingY;
				}
			}
			else {
				System.err.println("Wrong parameters given for a SpriteSheet image. Wrong Xspacing or sprite width.");							}
		}
		else {
			System.err.println("Wrong parameters given for a SpriteSheet image. Wrong Yspacing or sprite height.");
		}
	}
	
	
	//GETTERS
	
	public BufferedImage getSpriteSheet() {
		return spriteSheet;
	}
	
	public BufferedImage getSprite(int x, int y, int width, int height) {
		return spriteSheet.getSubimage(x, y, width, height);
	}
	
	public int getSpriteWidth() {
		return spriteWidth;
	}

	public int getSpriteHeight() {
		return spriteHeight;
	}

	public int getSpacingX() {
		return spacingX;
	}

	public int getSpacingY() {
		return spacingY;
	}

	public List<BufferedImage> getSprites() {
		return sprites;
	}
	
}
