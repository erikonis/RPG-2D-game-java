package rpg.browser.awt.geom;

import org.teavm.jso.JSObject;

/** Remembers the matrix of a canvas, to return to it later. */
public final class AffineTransform {
    public final JSObject matrix;

    public AffineTransform(JSObject matrix) {
        this.matrix = matrix;
    }
}
