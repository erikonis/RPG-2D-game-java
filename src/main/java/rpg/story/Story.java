package rpg.story;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import rpg.Resources;
import rpg.item.Item;
import rpg.world.World;

/** All texts of the game: conversations, goals and shops. They are read from text files. */
public final class Story {
    /** A step of the quest. It is complete once its condition holds. */
    public record Goal(Condition done, String text) {
    }

    private final Map<String, List<Conversation>> conversations = new LinkedHashMap<>();
    private final List<Goal> goals = new ArrayList<>();
    private final Map<String, List<Item>> shops = new LinkedHashMap<>();

    public Story() {
        readConversations(Resources.lines("/story/conversations.txt"));
        for (String line : Resources.lines("/story/goals.txt")) {
            if (isContent(line)) {
                String[] parts = line.split("\\|", 2);
                goals.add(new Goal(new Condition(parts[0]), parts[1].strip()));
            }
        }
        for (String line : Resources.lines("/story/shops.txt")) {
            if (isContent(line)) {
                String[] parts = line.split(":", 2);
                shops.put(parts[0].strip(), Arrays.stream(parts[1].strip().split("\\s+")).map(Item::of).toList());
            }
        }
    }

    private static boolean isContent(String line) {
        return !line.isBlank() && !line.startsWith("//");
    }

    /**
     * A line with "@" begins a person, "when" a situation, "&gt;" an effect. Every other line is a page of text.
     */
    private void readConversations(List<String> lines) {
        String person = null;
        String speaker = null;
        Condition condition = null;
        List<String> pages = new ArrayList<>();
        List<String> effects = new ArrayList<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (!isContent(line)) continue;
            boolean header = line.startsWith("@");
            if (header || line.startsWith("when ") || line.equals("otherwise")) {
                if (condition != null) keep(person, speaker, condition, pages, effects);
                pages = new ArrayList<>();
                effects = new ArrayList<>();
                condition = null;
                if (header) {
                    String[] parts = line.substring(1).split("\\|", 2);
                    person = parts[0].strip();
                    speaker = parts[1].strip();
                } else {
                    condition = line.equals("otherwise") ? Condition.ALWAYS : new Condition(line.substring(5));
                }
            } else if (line.startsWith(">")) {
                effects.add(line.substring(1).strip());
            } else {
                pages.add(line);
            }
        }
        if (condition != null) keep(person, speaker, condition, pages, effects);
    }

    private void keep(String person, String speaker, Condition condition, List<String> pages, List<String> effects) {
        conversations.computeIfAbsent(person, key -> new ArrayList<>())
                .add(new Conversation(person, speaker, condition, List.copyOf(pages), List.copyOf(effects)));
    }

    /** What a person says now: the first conversation whose condition holds. */
    public Conversation conversation(String person, World world) {
        for (Conversation conversation : conversations.getOrDefault(person, List.of())) {
            if (conversation.condition().test(world)) return conversation;
        }
        throw new IllegalArgumentException("Nothing to say: " + person);
    }

    /** The first goal that is not yet reached, or null at the end. */
    public Goal goal(World world) {
        for (Goal goal : goals) if (!goal.done().test(world)) return goal;
        return null;
    }

    public List<Goal> goals() {
        return List.copyOf(goals);
    }

    public List<Item> shop(String name) {
        List<Item> goods = shops.get(name);
        if (goods == null) throw new IllegalArgumentException("Unknown shop: " + name);
        return goods;
    }

    public Map<String, List<Conversation>> conversations() {
        return conversations;
    }
}
