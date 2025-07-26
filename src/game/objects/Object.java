package game.objects;

import game.constants.GameConstants;
import gui.view.GamePanel;

import java.awt.*;
import java.awt.image.BufferedImage;

import static game.constants.GameConstants.TILE_SIZE;

public abstract class Object {
    public BufferedImage image;
    public String name;
    public int worldX;
    public int worldY;
    public boolean collision = false;


    public void draw(Graphics2D g2, GamePanel gp){

        for (int row = 0; row < gp.maxWorldRow; row++) {

            for (int col = 0; col < gp.maxWorldCol; col++) {

                int renderX = worldX - gp.player.getWorldX() + gp.player.getScreenX();
                int renderY = worldY - gp.player.getWorldY() + gp.player.getScreenY();


                // Check if the tile is within the player's view
                if( worldX > gp.player.getWorldX() - gp.player.getScreenX() - GameConstants.TILE_SIZE
                        && worldX < gp.player.getWorldX() + gp.player.getScreenX() + GameConstants.TILE_SIZE
                        && worldY > gp.player.getWorldY() - gp.player.getScreenY() - GameConstants.TILE_SIZE
                        && worldY < gp.player.getWorldY() + gp.player.getScreenY() + GameConstants.TILE_SIZE*2
                ) {
                    if (this.image != null) {
                        g2.drawImage(this.image, renderX, renderY, TILE_SIZE,
                                TILE_SIZE, null);
                    }
                }
            }
        }


    };

    public abstract void update();
}
