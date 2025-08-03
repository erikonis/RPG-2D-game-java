package game.logic;

import game.constants.GameConstants;
import game.entities.Entity;
import game.map.MapManager;
import game.map.Tile;
import game.objects.ObjectManager;
import game.objects.SuperObject;
import gui.view.GamePanel;

import java.util.ArrayList;
import java.util.Collection;

public class CollisionChecker {

    GamePanel gp;
    MapManager mapM;
    ObjectManager objectM;


    /**
     * Constructor for CollisionChecker.
     *
     * @param gp            - GamePanel instance to access game state and rendering.
     * @param mapManager    - MapManager instance to access the game map.
     * @param objectManager - ObjectManager instance to manage game objects.
     */
    public CollisionChecker(GamePanel gp, MapManager mapManager, ObjectManager objectManager) {
        this.gp = gp;
        this.mapM = mapManager;
        this.objectM = objectManager;
    }

    public void checkTile(Entity entity) {

        // If the entity is in noClip mode, it can pass through tiles without collision
        if (entity.noClip) return;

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
                    tile1 = mapM.map.get(entityTopRow).get(entityLeftCol).collision || mapM.propsMap.get(entityTopRow).get(entityLeftCol).collision;
                    tile2 = mapM.map.get(entityTopRow).get(entityRightCol).collision || mapM.propsMap.get(entityTopRow).get(entityRightCol).collision;

                    entity.collisionUp = tile1 || tile2;
                    break;

                case DOWN:
                    entityBottomRow = (entityCollisionBottomY + entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = mapM.map.get(entityBottomRow).get(entityLeftCol).collision || mapM.propsMap.get(entityBottomRow).get(entityLeftCol).collision;
                    tile2 = mapM.map.get(entityBottomRow).get(entityRightCol).collision || mapM.propsMap.get(entityBottomRow).get(entityRightCol).collision;

                    entity.collisionDown = tile1 || tile2;
                    break;

                case RIGHT:
                    entityRightCol = (entityCollisionRightX + entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = mapM.map.get(entityTopRow).get(entityRightCol).collision || mapM.propsMap.get(entityTopRow).get(entityRightCol).collision;
                    tile2 = mapM.map.get(entityBottomRow).get(entityRightCol).collision || mapM.propsMap.get(entityBottomRow).get(entityRightCol).collision;

                    entity.collisionRight = tile1 || tile2;
                    break;

                case LEFT:
                    entityLeftCol = (entityCollisionLeftX - entity.getSpeed()) / GameConstants.TILE_SIZE;
                    tile1 = mapM.map.get(entityTopRow).get(entityLeftCol).collision || mapM.propsMap.get(entityTopRow).get(entityLeftCol).collision;
                    tile2 = mapM.map.get(entityBottomRow).get(entityLeftCol).collision || mapM.propsMap.get(entityBottomRow).get(entityLeftCol).collision;

                    entity.collisionLeft = tile1 || tile2;
                    break;

                case UP_RIGHT:
                    int dx = entity.getSpeed();
                    int dy = -entity.getSpeed();

                    // Check UP only
                    int topRow = (entityCollisionTopY + dy) / GameConstants.TILE_SIZE;
                    boolean flag = false;
                    for (int col = entityLeftCol; col <= entityRightCol; col++) {
                        if (mapM.map.get(topRow).get(col).collision || mapM.propsMap.get(topRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionUp = flag;

                    // Check RIGHT only
                    int rightCol = (entityCollisionRightX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (mapM.map.get(row).get(rightCol).collision || mapM.propsMap.get(row).get(rightCol).collision) {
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
                        if (mapM.map.get(topRow).get(col).collision || mapM.propsMap.get(topRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionUp = flag;

                    // Check LEFT only
                    int leftCol = (entityCollisionLeftX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (mapM.map.get(row).get(leftCol).collision || mapM.propsMap.get(row).get(leftCol).collision) {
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
                        if (mapM.map.get(bottomRow).get(col).collision || mapM.propsMap.get(bottomRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionDown = flag;

                    // Check RIGHT only
                    rightCol = (entityCollisionRightX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (mapM.map.get(row).get(rightCol).collision || mapM.propsMap.get(row).get(rightCol).collision) {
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
                        if (mapM.map.get(bottomRow).get(col).collision || mapM.propsMap.get(bottomRow).get(col).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionDown = flag;

                    // Check LEFT only
                    leftCol = (entityCollisionLeftX + dx) / GameConstants.TILE_SIZE;
                    flag = false;
                    for (int row = entityTopRow; row <= entityBottomRow; row++) {
                        if (mapM.map.get(row).get(leftCol).collision || mapM.propsMap.get(row).get(leftCol).collision) {
                            flag = true;
                            break;
                        }
                    }

                    entity.collisionLeft = flag;

                    break;
            }
        } catch (IndexOutOfBoundsException e) {
            entity.collisionUp = false;
            entity.collisionDown = false;
            entity.collisionLeft = false;
            entity.collisionRight = false;
            return;
        }
    }

    public void checkObject(Entity entity) {
        Collection<SuperObject> objects = this.objectM.getObjects().keySet();

        for (SuperObject obj : objects) {
            int defaultEntityAreaX = entity.solidArea.x;
            int defaultEntityAreaY = entity.solidArea.y;
            int defaultObjectAreaX = obj.solidArea.x;
            int defaultObjectAreaY = obj.solidArea.y;

            // Set solid areas to world positions
            entity.solidArea.x = entity.getWorldX() + defaultEntityAreaX;
            entity.solidArea.y = entity.getWorldY() + defaultEntityAreaY;
            obj.solidArea.x = obj.worldX + defaultObjectAreaX;
            obj.solidArea.y = obj.worldY + defaultObjectAreaY;

            //System.out.println("Enity solid area coordinates: " + entity.solidArea.x + ", " + entity.solidArea.y);
            //System.out.println("Object solid area coordinates: " + obj.solidArea.x + ", " + obj.solidArea.y);

            // Predict next position
            int dx = 0, dy = 0;
            switch (entity.getDirection()) {
                case UP:
                    dy = -entity.getSpeed();
                    break;
                case DOWN:
                    dy = entity.getSpeed();
                    break;
                case LEFT:
                    dx = -entity.getSpeed();
                    break;
                case RIGHT:
                    dx = entity.getSpeed();
                    break;
                case UP_LEFT:
                    dx = -entity.getDiagonalAxisSpeed();
                    dy = -entity.getDiagonalAxisSpeed();
                    break;
                case UP_RIGHT:
                    dx = entity.getDiagonalAxisSpeed();
                    dy = -entity.getDiagonalAxisSpeed();
                    break;
                case DOWN_LEFT:
                    dx = -entity.getDiagonalAxisSpeed();
                    dy = entity.getDiagonalAxisSpeed();
                    break;
                case DOWN_RIGHT:
                    dx = entity.getDiagonalAxisSpeed();
                    dy = entity.getDiagonalAxisSpeed();
                    break;
            }


            entity.solidArea.y += dy;

            if (entity.solidArea.intersects(obj.solidArea)) {
                obj.collides(entity);
                if (obj.collision && !entity.noClip) {
                    if (dy < 0) entity.collisionUp = true;
                    if (dy > 0) entity.collisionDown = true;
                }
            }

            entity.solidArea.y -= dy;
            entity.solidArea.x += dx;

            if (entity.solidArea.intersects(obj.solidArea)) {
                obj.collides(entity);
                if (obj.collision && !entity.noClip) {
                    if (dx < 0) entity.collisionLeft = true;
                    if (dx > 0) entity.collisionRight = true;
                }
            }

            // Reset solid areas
            entity.solidArea.x = defaultEntityAreaX;
            entity.solidArea.y = defaultEntityAreaY;
            obj.solidArea.x = defaultObjectAreaX;
            obj.solidArea.y = defaultObjectAreaY;
        }

        this.objectM.recycle();
    }
}
