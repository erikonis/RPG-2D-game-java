package rpg.world;

/**
 * Something that happened in the world and that has to be seen or heard. The world only collects events.
 * Screens, sounds and effects react to them.
 */
public record Event(Kind kind, String text, double x, double y) {

    public enum Kind {
        /** Play the sound {@code text}. */
        SOUND,
        /** Show {@code text} for a moment. */
        MESSAGE,
        /** Open the conversation {@code text}. */
        CONVERSATION,
        /** Open the shop {@code text}. */
        SHOP,
        /** A new level was entered. */
        LEVEL,
        /** Show the effect {@code text} at a place. */
        EFFECT,
        /** Show a number that rises from a place. */
        NUMBER,
        /** The game should be saved. */
        SAVE,
        /** The player was defeated. */
        DEFEAT,
        /** The story is complete. */
        VICTORY
    }
}
