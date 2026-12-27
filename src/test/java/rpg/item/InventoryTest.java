package rpg.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class InventoryTest {
    private final Inventory inventory = new Inventory();

    @Test
    void takesBetterWeaponsIntoTheHand() {
        inventory.add(Item.SWORD, 1);
        inventory.add(Item.STICK, 1);
        assertEquals(Item.SWORD, inventory.weapon());
        inventory.add(Item.KATANA, 1);
        assertEquals(Item.KATANA, inventory.weapon());
    }

    @Test
    void takesNothingIfThereIsNotEnough() {
        inventory.add(Item.POTION, 2);
        assertFalse(inventory.take(Item.POTION, 3));
        assertEquals(2, inventory.count(Item.POTION));
        assertTrue(inventory.take(Item.POTION, 2));
        assertFalse(inventory.has(Item.POTION));
    }

    @Test
    void neverSpendsMoreThanThereIs() {
        inventory.earn(9);
        assertFalse(inventory.pay(10));
        assertTrue(inventory.pay(9));
        assertEquals(0, inventory.gold());
    }

    @Test
    void replacesASoldWeaponByTheBestOneLeft() {
        inventory.add(Item.STICK, 1);
        inventory.add(Item.SWORD, 1);
        assertTrue(inventory.sell(Item.SWORD));
        assertEquals(Item.STICK, inventory.weapon());
        assertEquals(Item.SWORD.worth, inventory.gold());
    }

    @Test
    void keepsTheLastWeaponAndTheKeys() {
        inventory.add(Item.STICK, 1);
        inventory.add(Item.GOLD_KEY, 1);
        assertFalse(inventory.sell(Item.STICK));
        assertFalse(inventory.sell(Item.GOLD_KEY));
    }

    @Test
    void putsAShieldAway() {
        inventory.add(Item.SHIELD, 1);
        inventory.equip(Item.SHIELD);
        assertNull(inventory.shield());
    }

    /** Buying and selling again must not be a way to earn gold. */
    @Test
    void nothingIsWorthMoreThanItsPrice() {
        for (Item item : Item.values()) if (item.price > 0) assertTrue(item.worth < item.price, item.title);
    }
}
