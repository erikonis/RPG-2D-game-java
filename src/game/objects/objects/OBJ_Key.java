package game.objects.objects;

import game.constants.ObjectConstants;
import game.entities.Entity;
import game.entities.Inventory;
import game.objects.Item;
import game.objects.SuperObject;

import javax.imageio.ImageIO;

public class OBJ_Key extends SuperObject implements Item {

    private final String doorID;

    public OBJ_Key(String name, String doorID) {
        this.name = name;
        this.doorID = doorID;
        this.collision = ObjectConstants.KEY.getCollision(); // Keys typically have collision to prevent passing through them
        try{
            this.image = ImageIO.read(getClass().getResourceAsStream("/resources/textures/objects/key.png"));
        }
        catch (Exception e){
            System.err.println("Failed to load key image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String getDoorID() {
        return doorID;
    }

    @Override
    public void update() {}

    @Override
    public void collides(Entity entity) {
        if (entity instanceof Inventory entityInventory){
            OBJ_Key copy = new OBJ_Key(this.name, this.doorID);
            if(!entityInventory.hasKey(this) && entityInventory.addKey(copy)) {
                System.out.println("Collected key: " + this.name);
                this.onRemove.accept(this);
            }
            else{
                System.out.println("Could not collect key: " + this.name);
            }
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof OBJ_Key key) {
            return key.getName().equals(this.getName()) && key.getDoorID().equals(this.getDoorID());
        }
        return false;
    }
}
