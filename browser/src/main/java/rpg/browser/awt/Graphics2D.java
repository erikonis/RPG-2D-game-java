package rpg.browser.awt;

import java.awt.Color;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.canvas.CanvasRenderingContext2D;

import rpg.browser.awt.geom.AffineTransform;
import rpg.browser.awt.image.BufferedImage;
import rpg.browser.awt.image.ImageObserver;

/** Passes everything the game draws on to a canvas. */
public final class Graphics2D {
    private final CanvasRenderingContext2D context;
    private Composite composite;

    /** Begins without any settings of an earlier drawing on the same canvas. */
    public Graphics2D(CanvasRenderingContext2D context) {
        this.context = context;
        context.setTransform(1, 0, 0, 1, 0, 0);
        setComposite(AlphaComposite.SrcOver);
        smooth(context, false);
    }

    public void dispose() {
    }

    public void setColor(Color colour) {
        context.setFillStyle(css(colour));
    }

    /** The class Color itself comes from TeaVM. */
    static String css(Color colour) {
        return "rgba(" + colour.getRed() + "," + colour.getGreen() + "," + colour.getBlue() + "," + colour.getAlpha() / 255.0 + ")";
    }

    public void setPaint(Paint paint) {
        ((RadialGradientPaint) paint).applyTo(context);
    }

    public Composite getComposite() {
        return composite;
    }

    public void setComposite(Composite composite) {
        this.composite = composite;
        AlphaComposite values = (AlphaComposite) composite;
        context.setGlobalCompositeOperation(values.operation);
        context.setGlobalAlpha(values.alpha);
    }

    public void setRenderingHint(RenderingHints.Key key, Object value) {
        smooth(context, value == RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    }

    public void fillRect(int x, int y, int width, int height) {
        // The game may ask for nothing, but a canvas would draw a negative size towards the other side.
        if (width > 0 && height > 0) context.fillRect(x, y, width, height);
    }

    /** Row by row, because the edge of a circle on a canvas would be blurred. */
    public void fillOval(int x, int y, int width, int height) {
        for (int row = 0; row < height; row++) {
            double fromCentre = (row + 0.5) / height * 2 - 1;
            int half = (int) Math.round(Math.sqrt(1 - fromCentre * fromCentre) * width / 2);
            fillRect(x + width / 2 - half, y + row, 2 * half, 1);
        }
    }

    public boolean drawImage(Image image, int x, int y, ImageObserver observer) {
        BufferedImage picture = (BufferedImage) image;
        return drawImage(image, x, y, picture.getWidth(), picture.getHeight(), observer);
    }

    public boolean drawImage(Image image, int x, int y, int width, int height, ImageObserver observer) {
        BufferedImage picture = (BufferedImage) image;
        return drawImage(image, x, y, x + width, y + height, 0, 0, picture.getWidth(), picture.getHeight(), observer);
    }

    public boolean drawImage(Image image, int left, int top, int right, int bottom,
            int fromLeft, int fromTop, int fromRight, int fromBottom, ImageObserver observer) {
        BufferedImage picture = (BufferedImage) image;
        if (fromRight > fromLeft && fromBottom > fromTop) {
            context.drawImage(picture.source, picture.left + fromLeft, picture.top + fromTop, fromRight - fromLeft,
                    fromBottom - fromTop, left, top, right - left, bottom - top);
        }
        return true;
    }

    public void translate(int x, int y) {
        context.translate(x, y);
    }

    public void translate(double x, double y) {
        context.translate(x, y);
    }

    public void scale(double x, double y) {
        context.scale(x, y);
    }

    public void rotate(double angle) {
        context.rotate(angle);
    }

    public AffineTransform getTransform() {
        return new AffineTransform(matrix(context));
    }

    public void setTransform(AffineTransform transform) {
        setMatrix(context, transform.matrix);
    }

    @JSBody(params = {"context", "on"}, script = "context.imageSmoothingEnabled = on;")
    private static native void smooth(CanvasRenderingContext2D context, boolean on);

    @JSBody(params = "context", script = "return context.getTransform();")
    private static native JSObject matrix(CanvasRenderingContext2D context);

    @JSBody(params = {"context", "matrix"}, script = "context.setTransform(matrix);")
    private static native void setMatrix(CanvasRenderingContext2D context, JSObject matrix);
}
