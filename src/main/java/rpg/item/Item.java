package rpg.item;

/**
 * Everything that can be carried. A weapon has a strength and food heals. A price or worth of 0 means that
 * nobody sells or buys it.
 */
public enum Item {
    STICK("Walking Stick", "Better than bare hands.", Kind.WEAPON, 1, 0, 1),
    SWORD("Short Sword", "Forged by Smith Tomo. Strength 2.", Kind.WEAPON, 2, 0, 12),
    KATANA("Katana", "Light and sharp. Strength 3.", Kind.WEAPON, 3, 60, 30),
    SHIELD("Shield", "Stops shots and halves blows.", Kind.SHIELD, 0, 35, 18),
    POTION("Potion", "Restores two hearts.", Kind.FOOD, 8, 10, 5),
    SILVER_KEY("Silver Key", "Opens a stone door.", Kind.KEY, 0, 0, 0),
    GOLD_KEY("Gold Key", "Opens the old mine.", Kind.KEY, 0, 0, 0),
    EMBER("Ember", "The flame of the village lantern.", Kind.TREASURE, 0, 0, 0);

    public enum Kind { WEAPON, SHIELD, FOOD, KEY, TREASURE }

    public final String title;
    public final String text;
    public final Kind kind;
    public final int power;
    /** What a merchant asks for it. */
    public final int price;
    /** What a merchant pays for it. */
    public final int worth;

    Item(String title, String text, Kind kind, int power, int price, int worth) {
        this.title = title;
        this.text = text;
        this.kind = kind;
        this.power = power;
        this.price = price;
        this.worth = worth;
    }

    /** The name used in map, story and save files, and for the picture, for example "gold-key". */
    public String id() {
        return name().toLowerCase().replace('_', '-');
    }

    public static Item of(String id) {
        return valueOf(id.toUpperCase().replace('-', '_'));
    }
}
