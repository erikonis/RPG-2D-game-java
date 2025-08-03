package game.entities;

import game.objects.Item;
import game.objects.objects.OBJ_Key;

import java.util.Collection;
import java.util.Map;

public interface Inventory {
    /**
     * Adds an item to the inventory.
     * @param item The item to be added.
     */
    public boolean addItem(Item item);

    /**
     * Removes an item from the inventory.
     * @param item The item to be removed.
     */
    public boolean removeItem(Item item);

    /**
     * Checks if the inventory contains a specific item.
     * @param item The item to check for.
     * @return true if the item is in the inventory, false otherwise.
     */
    public boolean hasItem(Item item);

    /**
     * Gets the list of items in the inventory.
     * @return A collection of items currently in the inventory.
     */
    public Collection<Item> getItems();

    public boolean addKey(OBJ_Key key);
    public boolean removeKey(OBJ_Key key);
    public boolean hasKey(OBJ_Key key);
    public OBJ_Key getKey(String ID);
    public Map<String, OBJ_Key> getKeys();
    public boolean canUnlock(String doorID);
}
