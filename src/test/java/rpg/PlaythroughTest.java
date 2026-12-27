package rpg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.item.Item;
import rpg.story.Story;
import rpg.world.World;

/** Plays the story from the first conversation to the last. */
class PlaythroughTest {

    /** The whole quest without the optional parts. */
    static Bot play(long seed) {
        Bot bot = new Bot(World.start(seed));
        for (Runnable step : quest(bot)) {
            step.run();
            if (bot.defeated) break;
        }
        return bot;
    }

    static Runnable[] quest(Bot bot) {
        return new Runnable[] {
            () -> bot.use(25, 8), () -> bot.use(39, 15), () -> bot.leaveTo("forest"),
            () -> bot.use(37, 20), () -> bot.use(55, 40), () -> bot.use(57, 32), () -> bot.use(56, 16),
            () -> bot.use(53, 12), () -> bot.leaveTo("cave"),
            () -> bot.use(5, 36), () -> bot.use(50, 15), () -> bot.use(28, 12), () -> bot.use(9, 6), () -> bot.use(24, 6),
            () -> bot.leaveTo("crypt"), bot::fightAll,
            () -> bot.leaveTo("forest"), () -> bot.leaveTo("village"), () -> bot.use(23, 7)};
    }

    public static void main(String[] arguments) {
        int won = 0;
        for (int seed = 0; seed < 30; seed++) {
            Bot bot = play(seed);
            if (bot.won) won++;
            var player = bot.world.player();
            System.out.printf("%2d %s in %s after %d s, rank %d, health %d/%d, gold %d, potions %d used %d left%n", seed, bot.won ? "won " : "lost",
                    bot.world.level().id, bot.world.steps() / 60, player.rank(), player.health(), player.maxHealth(), player.inventory.gold(),
                    bot.potionsUsed, player.inventory.count(Item.POTION));
        }
        System.out.println(won + " of 30 won");
    }

    @Test
    void theStoryCanBeCompleted() {
        // The bot fights with simple rules and may lose. One victory shows that nothing blocks the way.
        Bot winner = null;
        for (int seed = 0; seed < 20 && winner == null; seed++) {
            Bot bot = play(seed);
            if (bot.won) winner = bot;
        }
        assertTrue(winner != null, "The bot never reached the end");
        assertNull(new Story().goal(winner.world), "All goals are complete");
        assertEquals("village", winner.world.level().id);
        assertTrue(winner.world.hasFlag("lantern-lit"));
        assertTrue(!winner.world.player().inventory.has(Item.EMBER), "The ember is in the lantern");
    }
}
