package rpg.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Deque;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.item.Item;

/** Movement, blows, shields and enemies on a small empty map. */
class MovementAndCombatTest {
    private World world;
    private Player player;

    /** A room of 12 by 9 cells without anything in it. */
    @BeforeEach
    void emptyRoom() {
        world = new World(7);
        world.enter("shop", "door");
        world.level().entities.clear();
        world.level().portals.clear();
        player = world.player();
        place(6, 4);
    }

    private void place(int column, int row) {
        player.x = Level.centre(column);
        player.y = Level.centre(row);
    }

    private void run(int steps, Intent intent) {
        for (int i = 0; i < steps; i++) world.update(intent);
    }

    private Enemy enemy(EnemyType type, double dx, double dy) {
        Enemy enemy = new Enemy(type, player.x + dx, player.y + dy, null);
        world.level().entities.add(enemy);
        return enemy;
    }

    @Test
    void diagonalStepsAreNotFaster() {
        double x = player.x;
        double y = player.y;
        run(10, Intent.move(1, 0));
        double straight = player.x - x;
        x = player.x;
        run(10, Intent.move(-1, -1));
        assertEquals(straight, Math.hypot(player.x - x, player.y - y), 0.01);
    }

    @Test
    void wallsStopThePlayerButLetThemSlideAlong() {
        place(6, 5);
        double x = player.x;
        run(120, Intent.move(-0.2, 1));
        assertFalse(world.level().touchesBlocked(player.box()));
        assertTrue(player.x < x - 10, "slides to the left while the wall below blocks");
    }

    @Test
    void oneBlowHurtsAnEnemyOnce() {
        player.inventory.add(Item.SWORD, 1);
        player.facing = Direction.RIGHT;
        Enemy cyclops = enemy(EnemyType.CYCLOPS, 18, 0);
        world.update(Intent.strike());
        run(Player.ATTACK_STEPS, Intent.NONE);
        assertEquals(EnemyType.CYCLOPS.health - Item.SWORD.power, cyclops.health());
    }

    @Test
    void withoutAWeaponNothingHappens() {
        player.facing = Direction.RIGHT;
        Enemy slime = enemy(EnemyType.SLIME, 18, 0);
        world.update(Intent.strike());
        run(Player.ATTACK_STEPS, Intent.NONE);
        assertEquals(EnemyType.SLIME.health, slime.health());
    }

    @Test
    void aDefeatedEnemyLeavesGoldAndExperience() {
        player.inventory.add(Item.KATANA, 1);
        player.facing = Direction.RIGHT;
        enemy(EnemyType.SLIME, 18, 0);
        for (int i = 0; i < 3; i++) {
            world.update(Intent.strike());
            run(30, Intent.move(0.4, 0));
        }
        run(200, Intent.NONE);
        assertEquals(EnemyType.SLIME.experience, player.experience());
        assertTrue(world.level().entities().stream().noneMatch(Enemy.class::isInstance));
    }

    @Test
    void afterAnInjuryThePlayerIsSafeForAMoment() {
        enemy(EnemyType.SLIME, 0, 0);
        run(1, Intent.NONE);
        int health = player.health();
        assertTrue(health < player.maxHealth());
        run(10, Intent.NONE);
        assertEquals(health, player.health());
    }

    @Test
    void aShieldStopsShotsFromTheFrontOnly() {
        player.inventory.add(Item.SHIELD, 1);
        player.facing = Direction.RIGHT;
        player.hurt(world, 2, player.x + 20, player.y, true);
        assertEquals(player.maxHealth(), player.health());
        run(30, Intent.NONE);
        player.facing = Direction.RIGHT;
        player.hurt(world, 2, player.x - 20, player.y, true);
        assertEquals(player.maxHealth() - 2, player.health());
    }

    @Test
    void nothingHitsWhileRolling() {
        world.update(new Intent(1, 0, false, false, true, false));
        player.hurt(world, 3, player.x, player.y, false);
        assertEquals(player.maxHealth(), player.health());
    }

    @Test
    void anEnemyChasesThePlayerItSees() {
        Enemy slime = enemy(EnemyType.SLIME, -55, 0);
        double before = slime.distanceTo(player);
        run(40, Intent.NONE);
        assertTrue(slime.distanceTo(player) < before - 10);
    }

    @Test
    void aPotionHealsAndIsUsedUp() {
        player.inventory.add(Item.POTION, 1);
        player.hurt(world, 9, player.x + 5, player.y, false);
        int health = player.health();
        world.update(new Intent(0, 0, false, false, false, true));
        assertEquals(health + Item.POTION.power, player.health());
        assertFalse(player.inventory.has(Item.POTION));
    }

    @Test
    void theWayLeadsAroundWhatStandsInBetween() {
        for (int row = 2; row <= 6; row++) world.level().entities.add(new Chest(Level.centre(6), Level.centre(row), "test", null, 1, false));
        Deque<int[]> path = Pathfinder.find(world.level(), 4, 3, 8, 3, 1000);
        assertFalse(path.isEmpty());
        assertTrue(path.stream().noneMatch(cell -> world.level().isOccupied(cell[0], cell[1])));
        assertEquals(8, path.size(), "the shortest way: two cells up, four across, two down");
    }

    @Test
    void thereIsNoWayIntoAWall() {
        assertTrue(Pathfinder.find(world.level(), 4, 4, 0, 0, 1000).isEmpty());
    }
}
