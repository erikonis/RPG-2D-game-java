package game.logic;

import game.constants.GameConstants;
import game.entities.Entity;
import game.map.Tile;
import gui.view.GamePanel;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity){

        // If the entity is in noClip mode, it can pass through tiles without collision
        if(entity.noClip) return;

        int entityCollisionLeftX = entity.getWorldX() + entity.solidArea.x;
        int entityCollisionRightX = entity.getWorldX() + entity.solidArea.x + entity.solidArea.width;
        int entityCollisionTopY = entity.getWorldY() + entity.solidArea.y;
        int entityCollisionBottomY = entity.getWorldY() + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityCollisionLeftX / GameConstants.TILE_SIZE;
        int entityRightCol = entityCollisionRightX / GameConstants.TILE_SIZE;
        int entityTopRow = entityCollisionTopY / GameConstants.TILE_SIZE;
        int entityBottomRow = entityCollisionBottomY / GameConstants.TILE_SIZE;

        boolean tile1, tile2, tile3;

        // Check for collision based on the entity's direction

        try {
            switch (entity.getDirection()) {
                case UP:
                    entityTopRow = (entityCollisionTopY - entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = gp.mapM.map.get(entityTopRow).get(entityLeftCol).collision || gp.mapM.propsMap.get(entityTopRow).get(entityLeftCol).collision;
                    tile2 = gp.mapM.map.get(entityTopRow).get(entityRightCol).collision || gp.mapM.propsMap.get(entityTopRow).get(entityRightCol).collision;

                    entity.collisionUp = tile1 || tile2;
                    break;

                case DOWN:
                    entityBottomRow = (entityCollisionBottomY + entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = gp.mapM.map.get(entityBottomRow).get(entityLeftCol).collision || gp.mapM.propsMap.get(entityBottomRow).get(entityLeftCol).collision;
                    tile2 = gp.mapM.map.get(entityBottomRow).get(entityRightCol).collision || gp.mapM.propsMap.get(entityBottomRow).get(entityRightCol).collision;

                    entity.collisionDown = tile1 || tile2;
                    break;

                case RIGHT:
                    entityRightCol = (entityCollisionRightX + entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = gp.mapM.map.get(entityTopRow).get(entityRightCol).collision || gp.mapM.propsMap.get(entityTopRow).get(entityRightCol).collision;
                    tile2 = gp.mapM.map.get(entityBottomRow).get(entityRightCol).collision || gp.mapM.propsMap.get(entityBottomRow).get(entityRightCol).collision;

                    entity.collisionRight = tile1|| tile2;
                    break;

                case LEFT:
                    entityLeftCol = (entityCollisionLeftX - entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = gp.mapM.map.get(entityTopRow).get(entityLeftCol).collision || gp.mapM.propsMap.get(entityTopRow).get(entityLeftCol).collision;
                    tile2 = gp.mapM.map.get(entityBottomRow).get(entityLeftCol).collision || gp.mapM.propsMap.get(entityBottomRow).get(entityLeftCol).collision;

                    entity.collisionLeft = tile1 || tile2;
                    break;

                case UP_RIGHT:
                    int dx = entity.getSpeed();
                    int dy = -entity.getSpeed();

                    // Check UP only
                    int topRow = (entityCollisionTopY + dy) / GameConstants.TILE_SIZE;
                    boolean flag = false;
                    for (int col = entityLeftCol; col <= entityRightCol; col++) {
                        if (gp.mapM.map.get(topRow).get(col).collision || gp.mapM.propsMap.get(topRow).get(col).collision) {
                             flag = true;
                            break;
                        }
                    }

                    entity.collisionUp = flag;

                    // Check RIGHT only
                    int rightCol = (entityCollisionRightX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (gp.mapM.map.get(row).get(rightCol).collision || gp.mapM.propsMap.get(row).get(rightCol).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionRight = flag;

                    break;

                case UP_LEFT:
                    dx = -entity.getSpeed();
                    dy = -entity.getSpeed();

                    // Check UP only
                    topRow = (entityCollisionTopY + dy) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int col = entityLeftCol; col <= entityRightCol; col++) {
                        if (gp.mapM.map.get(topRow).get(col).collision || gp.mapM.propsMap.get(topRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionUp = flag;

                    // Check LEFT only
                    int leftCol = (entityCollisionLeftX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (gp.mapM.map.get(row).get(leftCol).collision || gp.mapM.propsMap.get(row).get(leftCol).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionLeft = flag;

                    break;

                case DOWN_RIGHT:
                    dx = +entity.getSpeed();
                    dy = +entity.getSpeed();

                    // Check DOWN only
                    int bottomRow = (entityCollisionBottomY + dy) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int col = entityLeftCol; col <= entityRightCol; col++) {
                        if (gp.mapM.map.get(bottomRow).get(col).collision || gp.mapM.propsMap.get(bottomRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionDown = flag;

                    // Check RIGHT only
                    rightCol = (entityCollisionRightX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (gp.mapM.map.get(row).get(rightCol).collision || gp.mapM.propsMap.get(row).get(rightCol).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionRight = flag;

                    break;

                case DOWN_LEFT:
                    dx = -entity.getSpeed();
                    dy = +entity.getSpeed();

                    // Check DOWN only
                    bottomRow = (entityCollisionBottomY + dy) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int col = entityLeftCol; col <= entityRightCol; col++) {
                        if (gp.mapM.map.get(bottomRow).get(col).collision || gp.mapM.propsMap.get(bottomRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionDown = flag;

                    // Check LEFT only
                    leftCol = (entityCollisionLeftX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (gp.mapM.map.get(row).get(leftCol).collision || gp.mapM.propsMap.get(row).get(leftCol).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionLeft = flag;

                    break;
            }
        }
        catch (IndexOutOfBoundsException e){
            entity.collisionUp = false;
            entity.collisionDown = false;
            entity.collisionLeft = false;
            entity.collisionRight = false;
            return;
        }

    }
}
