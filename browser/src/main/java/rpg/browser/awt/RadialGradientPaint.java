package rpg.browser.awt;

import java.awt.Color;

import org.teavm.jso.canvas.CanvasGradient;
import org.teavm.jso.canvas.CanvasRenderingContext2D;

public final class RadialGradientPaint implements Paint {
    private final float x;
    private final float y;
    private final float radius;
    private final float[] fractions;
    private final Color[] colours;

    public RadialGradientPaint(float x, float y, float radius, float[] fractions, Color[] colours) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.fractions = fractions;
        this.colours = colours;
    }

    void applyTo(CanvasRenderingContext2D context) {
        CanvasGradient gradient = context.createRadialGradient(x, y, 0, x, y, radius);
        for (int i = 0; i < fractions.length; i++) gradient.addColorStop(fractions[i], Graphics2D.css(colours[i]));
        context.setFillStyle(gradient);
    }
}
