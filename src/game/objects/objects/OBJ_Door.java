package game.objects.objects;

import game.constants.ObjectConstants;
import game.entities.Entity;
import game.entities.Inventory;
import game.objects.SuperObject;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class OBJ_Door extends SuperObject {

    private String ID;
    private boolean locked = true;
    private boolean closed = true;
    private BufferedImage closedImage;
    private BufferedImage openImage;

    public OBJ_Door(String name, String ID) {
        this.name = name;
        this.ID = ID;
        this.collision = ObjectConstants.DOOR.getCollision(); // Doors typically have collision to prevent passing through them
        try {
            this.closedImage = ImageIO.read(getClass().getResourceAsStream("/resources/textures/objects/door.png"));
            this.openImage = ImageIO.read(getClass().getResourceAsStream("/resources/textures/objects/door_open.png"));
            this.image = this.closedImage; // Set the initial image to closed door
        } catch (Exception e) {
            System.err.println("Failed to load key image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update() {
    }

    public boolean toggleOpen() {
        if (locked) {
            return false; // Cannot open if locked or already open
        }
        closed = !closed; // Set the door to open
        this.collision = closed;
        this.image = closed ? this.closedImage : this.openImage; // Change the image based on the door state
        return true;
    }

    public boolean toggleLock() {
        if (!closed) return false; // Cannot lock if the door is open
        locked = !locked; // Toggle the lock state
        return true;
    }

    @Override
    public void collides(Entity entity) {
        if (entity instanceof Inventory objInv) {
            if (objInv.canUnlock(this.ID) && (this.locked || this.closed)) {
                if (this.locked) this.toggleLock();
                if (this.closed) this.toggleOpen();
                System.out.println("Door (" + this.ID + ") unlocked and opened!");
            }
        }
    }
}
