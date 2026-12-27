package rpg.story;

import java.util.function.Predicate;

import rpg.item.Item;
import rpg.world.World;

/**
 * A condition of the story, written as text: terms joined by "and", each optionally with "not" in front.
 * A term is the name of a flag, or "has:" and an item, such as in "met-elder and not has:sword".
 */
public final class Condition implements Predicate<World> {
    public static final Condition ALWAYS = new Condition("");
    private final String text;

    public Condition(String text) {
        this.text = text.strip();
    }

    @Override
    public boolean test(World world) {
        if (text.isEmpty()) return true;
        for (String term : text.split("\\s+and\\s+")) {
            boolean negated = term.startsWith("not ");
            String name = negated ? term.substring(4).strip() : term.strip();
            boolean holds = name.startsWith("has:")
                    ? world.player().inventory.has(Item.of(name.substring(4)))
                    : world.hasFlag(name);
            if (holds == negated) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return text;
    }
}
