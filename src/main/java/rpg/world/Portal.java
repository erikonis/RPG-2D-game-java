package rpg.world;

/** A place that leads to another level. */
public record Portal(Box box, String level, String spawn) {
}
