package rpg.world;

/** The kinds of enemies. Their numbers stand here, their behaviour in a {@link Mind}. */
public enum EnemyType {
    //       health damage speed sight experience gold width height flies boss
    SLIME(4, 1, 0.55, 80, 2, 2, 12, 8, false, false),
    BAT(3, 1, 1.25, 110, 3, 2, 10, 8, true, false),
    MUSHROOM(6, 2, 0.8, 70, 4, 4, 12, 8, false, false),
    SKULL(6, 2, 0.7, 130, 5, 5, 12, 10, false, false),
    CYCLOPS(16, 3, 0.75, 110, 12, 12, 12, 10, false, false),
    FLAME(4, 2, 0.95, 160, 3, 3, 12, 8, true, false),
    EMBER_SPIRIT(70, 3, 0.7, 400, 50, 60, 30, 22, true, true);

    public final int health;
    public final int damage;
    public final double speed;
    public final double sight;
    public final int experience;
    public final int gold;
    public final double width;
    public final double height;
    public final boolean flies;
    public final boolean boss;

    EnemyType(int health, int damage, double speed, double sight, int experience, int gold, double width, double height, boolean flies, boolean boss) {
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.sight = sight;
        this.experience = experience;
        this.gold = gold;
        this.width = width;
        this.height = height;
        this.flies = flies;
        this.boss = boss;
    }

    Mind mind() {
        return switch (this) {
            case SLIME, FLAME -> new Chaser(false);
            case MUSHROOM, CYCLOPS -> new Chaser(true);
            case BAT -> new Swooper();
            case SKULL -> new Shooter();
            case EMBER_SPIRIT -> new Boss();
        };
    }

    public String id() {
        return name().toLowerCase().replace('_', '-');
    }

    public static EnemyType of(String id) {
        return valueOf(id.toUpperCase().replace('-', '_'));
    }
}
