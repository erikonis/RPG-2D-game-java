package rpg.story;

import java.util.List;

import rpg.item.Item;
import rpg.world.Event;
import rpg.world.World;

/**
 * What somebody says in a certain situation, and what follows from it.
 *
 * @param effects commands such as "give potion 2" or "flag met-elder"
 */
public record Conversation(String person, String speaker, Condition condition, List<String> pages, List<String> effects) {

    /** Carries out the effects. Called once, after the last page. */
    public void finish(World world) {
        for (String effect : effects) {
            String[] words = effect.split("\\s+");
            switch (words[0]) {
                case "flag" -> world.setFlag(words[1]);
                case "give" -> {
                    world.give(Item.of(words[1]), number(words));
                    world.sound("item");
                }
                case "take" -> world.player().inventory.take(Item.of(words[1]), number(words));
                case "gold" -> {
                    world.player().inventory.earn(Integer.parseInt(words[1]));
                    world.message("Received " + words[1] + " gold");
                    world.sound("coin");
                }
                case "heart" -> {
                    world.player().addHeart();
                    world.message("One more heart");
                    world.sound("success");
                }
                case "shop" -> world.emit(Event.Kind.SHOP, words[1], 0, 0);
                case "sound" -> world.sound(words[1]);
                case "remove" -> world.removePerson(words[1]);
                case "save" -> world.emit(Event.Kind.SAVE, "", 0, 0);
                case "victory" -> world.emit(Event.Kind.VICTORY, "", 0, 0);
                default -> throw new IllegalArgumentException("Unknown effect in the story: " + effect);
            }
        }
    }

    private static int number(String[] words) {
        return words.length > 2 ? Integer.parseInt(words[2]) : 1;
    }
}
