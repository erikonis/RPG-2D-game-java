package rpg.browser;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasImageSource;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.events.MouseEvent;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;
import org.teavm.jso.dom.html.TextRectangle;

import rpg.screen.Controls.Action;
import rpg.screen.Game;

/**
 * The game in a web page. It does what the window does on a computer: it translates keys into actions, keeps the
 * time and enlarges the picture. The game only runs while its canvas has the focus, so that it neither takes keys
 * from the page around it nor goes on unseen.
 */
final class Page {
    private static final double STEP = 1000.0 / 60;
    private static final int MOST_STEPS_AT_ONCE = 5;

    /** Keys by their place on the keyboard. The tab key is missing because it must lead out of the game. */
    private static final Map<String, Action> KEYS = Map.ofEntries(
            Map.entry("KeyW", Action.UP), Map.entry("ArrowUp", Action.UP),
            Map.entry("KeyS", Action.DOWN), Map.entry("ArrowDown", Action.DOWN),
            Map.entry("KeyA", Action.LEFT), Map.entry("ArrowLeft", Action.LEFT),
            Map.entry("KeyD", Action.RIGHT), Map.entry("ArrowRight", Action.RIGHT),
            Map.entry("Space", Action.ATTACK), Map.entry("KeyJ", Action.ATTACK),
            Map.entry("KeyE", Action.USE), Map.entry("Enter", Action.USE), Map.entry("NumpadEnter", Action.USE),
            Map.entry("ShiftLeft", Action.ROLL), Map.entry("ShiftRight", Action.ROLL), Map.entry("KeyK", Action.ROLL),
            Map.entry("KeyQ", Action.DRINK), Map.entry("KeyI", Action.INVENTORY), Map.entry("KeyM", Action.MAP),
            Map.entry("Escape", Action.BACK));

    private final HTMLDocument document = HTMLDocument.current();
    private final HTMLElement stage = document.getElementById("stage");
    private final HTMLElement cover = document.getElementById("cover");
    private final HTMLElement label = document.querySelector("#cover span");
    private final HTMLCanvasElement canvas = (HTMLCanvasElement) document.getElementById("game");
    private final BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
    private final WebAudio audio = new WebAudio();
    private final Game game = new Game(audio, new StoredText("lost-lantern/saved-game"), new StoredText("lost-lantern/settings"));
    private final Pad pad = new Pad(game.controls);
    private boolean active;
    private boolean scheduled;
    private boolean fullScreen;
    private double last;
    private double owed;

    Page() {
        // A browser only allows the change to full screen after a key or a click.
        if (game.isFullScreen()) game.toggleFullScreen();
        game.controls.setTouch(isTouchScreen());
        listenToKeys();
        listenToTouch();
        cover.onClick(e -> canvas.focus());
        canvas.addEventListener("focus", e -> begin());
        canvas.addEventListener("blur", e -> stop());
        document.addEventListener("visibilitychange", e -> {
            if (isHidden()) leave();
            else if (document.getActiveElement() == canvas) begin();
        });
        document.addEventListener("fullscreenchange", e -> {
            if (!isInFullScreen() && game.isFullScreen()) game.toggleFullScreen();
        });
        Window.current().addEventListener("pagehide", e -> leave());
        Window.current().addEventListener("resize", e -> fit());
        game.update();
        fit();
        label.setInnerText(invitation("play"));
        // Another page can start the game with its own button and the address lost-lantern/#play.
        if ("#play".equals(Window.current().getLocation().getHash())) canvas.focus();
        cover.removeAttribute("disabled");
    }

    private static String invitation(String to) {
        return (isTouchScreen() ? "Tap to " : "Click to ") + to;
    }

    private void listenToKeys() {
        canvas.addEventListener("keydown", (EventListener<KeyboardEvent>) e -> {
            Action action = KEYS.get(e.getCode());
            if (action == null || e.isCtrlKey() || e.isAltKey() || e.isMetaKey()) return;
            // Otherwise the page would scroll.
            e.preventDefault();
            audio.wake();
            game.controls.setTouch(false);
            if (!e.isRepeat()) game.controls.press(action);
        });
        canvas.addEventListener("keyup", (EventListener<KeyboardEvent>) e -> {
            Action action = KEYS.get(e.getCode());
            if (action != null) game.controls.release(action);
        });
    }

    private void listenToTouch() {
        HTMLElement touch = document.getElementById("touch");
        // A touch beside the canvas must not take the focus away from it.
        touch.addEventListener("mousedown", e -> e.preventDefault());
        touch.addEventListener("contextmenu", e -> e.preventDefault());
        for (Action action : Action.values()) {
            HTMLElement button = touch.querySelector("[data-action=" + action + "]");
            if (button == null) continue;
            button.addEventListener("pointerdown", e -> {
                canvas.focus();
                game.controls.setTouch(true);
                game.controls.press(action);
            });
            for (String end : new String[] {"pointerup", "pointercancel"}) {
                button.addEventListener(end, e -> {
                    audio.wake();
                    game.controls.release(action);
                });
            }
        }
        HTMLElement pad = document.getElementById("pad");
        pad.addEventListener("pointerdown", (EventListener<MouseEvent>) e -> {
            canvas.focus();
            game.controls.setTouch(true);
            steer(directions(pad, e));
        });
        // A finger that touches the pad keeps sending its movements there, also beyond the edge.
        pad.addEventListener("pointermove", (EventListener<MouseEvent>) e -> {
            if (e.getButtons() != 0) steer(directions(pad, e));
        });
        for (String end : new String[] {"pointerup", "pointercancel"}) {
            pad.addEventListener(end, e -> {
                audio.wake();
                steer(EnumSet.noneOf(Action.class));
            });
        }
    }

    /** Eight directions: a finger between two arrows means both. */
    private static Set<Action> directions(HTMLElement pad, MouseEvent touch) {
        TextRectangle area = pad.getBoundingClientRect();
        double dx = touch.getClientX() - area.getLeft() - area.getWidth() / 2.0;
        double dy = touch.getClientY() - area.getTop() - area.getHeight() / 2.0;
        Set<Action> directions = EnumSet.noneOf(Action.class);
        if (Math.hypot(dx, dy) < area.getWidth() * 0.1) return directions;
        if (Math.abs(dx) > Math.abs(dy) * 0.4) directions.add(dx < 0 ? Action.LEFT : Action.RIGHT);
        if (Math.abs(dy) > Math.abs(dx) * 0.4) directions.add(dy < 0 ? Action.UP : Action.DOWN);
        return directions;
    }

    private void steer(Set<Action> directions) {
        for (Action action : EnumSet.range(Action.UP, Action.RIGHT)) {
            if (directions.contains(action)) game.controls.press(action);
            else game.controls.release(action);
        }
    }

    private void begin() {
        if (active || isHidden()) return;
        active = true;
        cover.setAttribute("hidden", "");
        audio.wake();
        last = 0;
        schedule();
    }

    private void stop() {
        if (!active) return;
        active = false;
        game.controls.releaseAll();
        game.pause();
        audio.sleep();
        show();
        label.setInnerText(invitation("continue"));
        cover.removeAttribute("hidden");
    }

    /** The page may be closed after this without another message. */
    private void leave() {
        if (!active) return;
        stop();
        game.leave();
    }

    private void schedule() {
        if (scheduled) return;
        scheduled = true;
        Window.requestAnimationFrame(this::frame);
    }

    /** The world always advances in equal steps, however often the screen shows a new picture. */
    private void frame(double now) {
        scheduled = false;
        if (!active) return;
        pad.read();
        double elapsed = last == 0 ? STEP : now - last;
        last = now;
        // On a screen with about 60 pictures per second, each one shows exactly one step. This looks smoothest.
        owed += Math.abs(elapsed - STEP) < 1.2 ? STEP : elapsed;
        int steps = 0;
        while (owed > STEP - 0.01 && steps < MOST_STEPS_AT_ONCE) {
            game.update();
            owed -= STEP;
            steps++;
        }
        if (steps == MOST_STEPS_AT_ONCE) owed = 0;
        if (steps > 0) show();
        if (fullScreen != game.isFullScreen()) {
            fullScreen = game.isFullScreen();
            if (fullScreen != isInFullScreen()) switchFullScreen(fullScreen, this::fullScreenRefused);
        }
        schedule();
    }

    private void fullScreenRefused() {
        if (game.isFullScreen()) game.toggleFullScreen();
    }

    /**
     * Chooses the size of the canvas. If a whole number of screen pixels for each pixel of the game nearly fills the
     * place, the picture is exact. Otherwise it is drawn larger than needed, and the browser makes it slightly smaller:
     * all pixels then look equally large.
     */
    private void fit() {
        double density = Window.current().getDevicePixelRatio();
        double width = stage.getClientWidth() * density;
        double height = stage.getClientHeight() * density;
        double scale = Math.min(width / Game.WIDTH, height / Game.HEIGHT);
        if (scale <= 0) return;
        if (Math.floor(scale) >= scale * 0.85) scale = Math.floor(scale);
        int pixels = (int) Math.ceil(scale);
        canvas.setWidth(Game.WIDTH * pixels);
        canvas.setHeight(Game.HEIGHT * pixels);
        double shownWidth = Math.floor(Game.WIDTH * scale);
        double shownHeight = Math.floor(Game.HEIGHT * scale);
        place(canvas, Math.floor((width - shownWidth) / 2) / density, Math.floor((height - shownHeight) / 2) / density,
                shownWidth / density, shownHeight / density);
        show();
    }

    private void show() {
        Graphics2D g = picture.createGraphics();
        game.draw(g);
        g.dispose();
        enlarge((CanvasRenderingContext2D) canvas.getContext("2d"), ((rpg.browser.awt.image.BufferedImage) (Object) picture).source,
                canvas.getWidth(), canvas.getHeight());
    }

    @JSBody(params = {"context", "picture", "width", "height"}, script = """
            context.imageSmoothingEnabled = false;
            context.drawImage(picture, 0, 0, width, height);""")
    private static native void enlarge(CanvasRenderingContext2D context, CanvasImageSource picture, int width, int height);

    @JSBody(params = {"element", "left", "top", "width", "height"}, script = """
            element.style.left = left + 'px';
            element.style.top = top + 'px';
            element.style.width = width + 'px';
            element.style.height = height + 'px';""")
    private static native void place(HTMLElement element, double left, double top, double width, double height);

    /** The same condition under which index.html shows the buttons. */
    @JSBody(script = "return matchMedia('(hover: none) and (pointer: coarse)').matches;")
    private static native boolean isTouchScreen();

    @JSBody(script = "return document.hidden;")
    private static native boolean isHidden();

    @JSBody(script = "return document.fullscreenElement != null;")
    private static native boolean isInFullScreen();

    @org.teavm.jso.JSFunctor
    private interface Refused extends JSObject {
        void run();
    }

    @JSBody(params = {"on", "refused"}, script = """
            if (!on) document.exitFullscreen();
            else if (!document.fullscreenEnabled) refused();
            else document.documentElement.requestFullscreen().then(null, refused);""")
    private static native void switchFullScreen(boolean on, Refused refused);
}
