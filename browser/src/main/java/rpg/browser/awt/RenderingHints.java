package rpg.browser.awt;

public final class RenderingHints {
    public static final class Key {
    }

    public static final Key KEY_INTERPOLATION = new Key();
    public static final Object VALUE_INTERPOLATION_BILINEAR = "smooth";
    public static final Object VALUE_INTERPOLATION_NEAREST_NEIGHBOR = "crisp";

    private RenderingHints() {
    }
}
