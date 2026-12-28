package rpg.browser.awt.image;

import org.teavm.jso.JSBody;
import org.teavm.jso.canvas.CanvasImageSource;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;

import rpg.browser.awt.Graphics2D;
import rpg.browser.awt.Image;

/** A picture from a file, an area of another picture, or a canvas to draw on. */
public final class BufferedImage extends Image {
    public final CanvasImageSource source;
    /** Where this picture begins in its source. */
    public final int left;
    public final int top;
    private final int width;
    private final int height;
    private CanvasRenderingContext2D context;

    private BufferedImage(CanvasImageSource source, int left, int top, int width, int height) {
        this.source = source;
        this.left = left;
        this.top = top;
        this.width = width;
        this.height = height;
    }

    public BufferedImage(CanvasImageSource file) {
        this(file, 0, 0, width(file), height(file));
    }

    public BufferedImage(int width, int height, int type) {
        this((HTMLCanvasElement) HTMLDocument.current().createElement("canvas"), 0, 0, width, height);
        HTMLCanvasElement canvas = (HTMLCanvasElement) source;
        canvas.setWidth(width);
        canvas.setHeight(height);
        context = context(canvas, type != java.awt.image.BufferedImage.TYPE_INT_RGB);
    }

    public Graphics2D createGraphics() {
        return new Graphics2D(context);
    }

    public BufferedImage getSubimage(int x, int y, int width, int height) {
        return new BufferedImage(source, left + x, top + y, width, height);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @JSBody(params = "source", script = "return source.width;")
    private static native int width(CanvasImageSource source);

    @JSBody(params = "source", script = "return source.height;")
    private static native int height(CanvasImageSource source);

    @JSBody(params = {"canvas", "transparent"}, script = "return canvas.getContext('2d', {alpha: transparent});")
    private static native CanvasRenderingContext2D context(HTMLCanvasElement canvas, boolean transparent);
}
