package rpg.item;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** What the player carries, holds in the hands, and owns in gold. */
public final class Inventory {
    private final Map<Item, Integer> items = new EnumMap<>(Item.class);
    private Item weapon;
    private Item shield;
    private int gold;

    public void add(Item item, int count) {
        if (count <= 0) throw new IllegalArgumentException("count must be positive: " + count);
        items.merge(item, count, Integer::sum);
        // The first shield and every better weapon are taken into the hand at once.
        if (item.kind == Item.Kind.WEAPON && (weapon == null || item.power > weapon.power)) weapon = item;
        if (item.kind == Item.Kind.SHIELD && shield == null) shield = item;
    }

    /** Removes items if there are enough of them. Nothing changes otherwise. */
    public boolean take(Item item, int count) {
        int left = count(item) - count;
        if (left < 0) return false;
        if (left > 0) {
            items.put(item, left);
        } else {
            items.remove(item);
            if (weapon == item) weapon = null;
            if (shield == item) shield = null;
        }
        return true;
    }

    /** Sells one item. The last weapon cannot be sold, because without it the game could not be completed. */
    public boolean sell(Item item) {
        if (item.worth == 0 || !has(item) || isLastWeapon(item)) return false;
        boolean inHand = weapon == item;
        take(item, 1);
        earn(item.worth);
        if (inHand && weapon == null) {
            for (Item other : items.keySet()) {
                if (other.kind == Item.Kind.WEAPON && (weapon == null || other.power > weapon.power)) weapon = other;
            }
        }
        return true;
    }

    public boolean isLastWeapon(Item item) {
        if (item.kind != Item.Kind.WEAPON) return false;
        int weapons = 0;
        for (Map.Entry<Item, Integer> entry : items.entrySet()) {
            if (entry.getKey().kind == Item.Kind.WEAPON) weapons += entry.getValue();
        }
        return weapons == 1;
    }

    public int count(Item item) {
        return items.getOrDefault(item, 0);
    }

    public boolean has(Item item) {
        return count(item) > 0;
    }

    /** Takes a weapon or shield into the hand, or puts it away if it is already there. */
    public void equip(Item item) {
        if (!has(item)) return;
        if (item.kind == Item.Kind.WEAPON) weapon = weapon == item ? null : item;
        if (item.kind == Item.Kind.SHIELD) shield = shield == item ? null : item;
    }

    public Item weapon() {
        return weapon;
    }

    public Item shield() {
        return shield;
    }

    public int gold() {
        return gold;
    }

    public void earn(int amount) {
        gold += amount;
    }

    public boolean pay(int amount) {
        if (amount > gold) return false;
        gold -= amount;
        return true;
    }

    public Map<Item, Integer> items() {
        return Collections.unmodifiableMap(items);
    }
}
