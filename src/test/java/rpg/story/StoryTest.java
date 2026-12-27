package rpg.story;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import rpg.item.Item;
import rpg.world.World;

class StoryTest {
    private final World world = new World(1);
    private final Story story = new Story();

    @Test
    void conditionsCombineFlagsAndItems() {
        Condition condition = new Condition("met-elder and not has:sword");
        assertFalse(condition.test(world));
        world.setFlag("met-elder");
        assertTrue(condition.test(world));
        world.player().inventory.add(Item.SWORD, 1);
        assertFalse(condition.test(world));
    }

    @Test
    void theElderGivesTheStickOnlyOnce() {
        story.conversation("elder", world).finish(world);
        assertTrue(world.hasFlag("met-elder"));
        story.conversation("elder", world).finish(world);
        assertEquals(1, world.player().inventory.count(Item.STICK));
    }

    @Test
    void goalsFollowTheStory() {
        assertEquals(story.goals().get(0), story.goal(world));
        world.setFlag("met-elder");
        assertEquals(story.goals().get(1), story.goal(world));
    }

    /** The pixel font has only these characters. Others would be missing on the screen. */
    @Test
    void allTextsCanBeWritten() {
        for (List<Conversation> person : story.conversations().values()) {
            for (Conversation conversation : person) {
                for (String page : conversation.pages()) assertTrue(page.matches("[ -~]+"), page);
            }
        }
        for (Item item : Item.values()) assertTrue((item.title + item.text).matches("[ -~]+"));
    }
}
