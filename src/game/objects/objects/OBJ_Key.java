package game.objects.objects;

import game.objects.Inventorizable;
import game.objects.Object;

import javax.imageio.ImageIO;

public class OBJ_Key extends Object implements Inventorizable {

    private String doorID;

    public OBJ_Key(String name, String doorID) {
        this.name = name;
        this.doorID = doorID;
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
    public void update() {
        // Key does not have any specific update logic
    }

}
