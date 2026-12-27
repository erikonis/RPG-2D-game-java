package rpg;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.locks.LockSupport;

import javax.swing.JFrame;

import rpg.audio.Speakers;
import rpg.screen.Controls.Action;
import rpg.screen.Game;
import rpg.view.Images;

/** The window. It translates keys into actions, keeps the time and enlarges the picture of the game to fit. */
public final class GameWindow {
    private static final long STEP = 1_000_000_000L / 60;
    /** After a long interruption the game goes on normally instead of catching up. */
    private static final int MOST_STEPS_AT_ONCE = 5;

    private static final Map<Integer, Action> KEYS = Map.ofEntries(
            Map.entry(KeyEvent.VK_W, Action.UP), Map.entry(KeyEvent.VK_UP, Action.UP),
            Map.entry(KeyEvent.VK_S, Action.DOWN), Map.entry(KeyEvent.VK_DOWN, Action.DOWN),
            Map.entry(KeyEvent.VK_A, Action.LEFT), Map.entry(KeyEvent.VK_LEFT, Action.LEFT),
            Map.entry(KeyEvent.VK_D, Action.RIGHT), Map.entry(KeyEvent.VK_RIGHT, Action.RIGHT),
            Map.entry(KeyEvent.VK_SPACE, Action.ATTACK), Map.entry(KeyEvent.VK_J, Action.ATTACK),
            Map.entry(KeyEvent.VK_E, Action.USE), Map.entry(KeyEvent.VK_ENTER, Action.USE),
            Map.entry(KeyEvent.VK_SHIFT, Action.ROLL), Map.entry(KeyEvent.VK_K, Action.ROLL),
            Map.entry(KeyEvent.VK_Q, Action.DRINK),
            Map.entry(KeyEvent.VK_I, Action.INVENTORY), Map.entry(KeyEvent.VK_TAB, Action.INVENTORY),
            Map.entry(KeyEvent.VK_M, Action.MAP), Map.entry(KeyEvent.VK_ESCAPE, Action.BACK));

    private final JFrame frame;
    private final Canvas canvas = new Canvas();
    private final Game game;
    private final BufferedImage picture = new BufferedImage(Game.WIDTH, Game.HEIGHT, BufferedImage.TYPE_INT_RGB);
    private volatile boolean running = true;
    private volatile boolean lostFocus;
    private boolean fullScreen;
    /** Place and size before the change to full screen. */
    private Rectangle normalBounds;

    public GameWindow(String title, Path folder) {
        game = new Game(new Speakers(), folder, () -> running = false);
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                running = false;
            }
        });
        canvas.setBackground(Color.BLACK);
        canvas.setIgnoreRepaint(true);
        // The tab key would otherwise move the focus instead of opening the inventory.
        canvas.setFocusTraversalKeysEnabled(false);
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) game.toggleFullScreen();
                Action action = KEYS.get(e.getKeyCode());
                if (action != null) game.controls.press(action);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                Action action = KEYS.get(e.getKeyCode());
                if (action != null) game.controls.release(action);
            }
        });
        canvas.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                game.controls.releaseAll();
                lostFocus = true;
            }
        });
        int scale = largestScale();
        canvas.setPreferredSize(new Dimension(Game.WIDTH * scale, Game.HEIGHT * scale));
        frame.add(canvas);
        frame.setIconImage(Images.frame("actors/hero-idle", 0, 0, 32, 32).getSubimage(8, 9, 16, 16));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        canvas.createBufferStrategy(2);
        canvas.requestFocus();
    }

    /** The largest whole number with which the window still fits comfortably on the screen. */
    private static int largestScale() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        return Math.max(1, (int) Math.min(screen.width * 0.85 / Game.WIDTH, screen.height * 0.85 / Game.HEIGHT));
    }

    /**
     * Runs until the player leaves. The world always advances in equal steps, however fast the computer is.
     * Between two steps the thread sleeps, so the processor has little to do.
     */
    public void run() {
        long next = System.nanoTime();
        while (running) {
            if (lostFocus) {
                lostFocus = false;
                game.pause();
            }
            int steps = 0;
            while (System.nanoTime() >= next && steps < MOST_STEPS_AT_ONCE) {
                game.update();
                next += STEP;
                steps++;
            }
            if (steps == MOST_STEPS_AT_ONCE) next = System.nanoTime() + STEP;
            if (steps > 0) show();
            if (fullScreen != game.isFullScreen()) switchFullScreen();
            long rest = next - System.nanoTime();
            if (rest > 0) LockSupport.parkNanos(rest);
        }
        game.leave();
        frame.dispose();
    }

    private void show() {
        Graphics2D g = picture.createGraphics();
        game.draw(g);
        g.dispose();
        BufferStrategy buffers = canvas.getBufferStrategy();
        if (buffers == null) return;
        int width = canvas.getWidth();
        int height = canvas.getHeight();
        double scale = Math.min((double) width / Game.WIDTH, (double) height / Game.HEIGHT);
        // Whole numbers keep every pixel equally large. Only in very small windows this is not possible.
        if (scale >= 1) scale = Math.floor(scale);
        int shownWidth = (int) (Game.WIDTH * scale);
        int shownHeight = (int) (Game.HEIGHT * scale);
        do {
            Graphics2D screen = (Graphics2D) buffers.getDrawGraphics();
            screen.setColor(Color.BLACK);
            screen.fillRect(0, 0, width, height);
            screen.drawImage(picture, (width - shownWidth) / 2, (height - shownHeight) / 2, shownWidth, shownHeight, null);
            screen.dispose();
            buffers.show();
        } while (buffers.contentsLost());
        Toolkit.getDefaultToolkit().sync();
    }

    private void switchFullScreen() {
        fullScreen = game.isFullScreen();
        try {
            EventQueue.invokeAndWait(() -> {
                GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                if (fullScreen) normalBounds = frame.getBounds();
                frame.dispose();
                frame.setUndecorated(fullScreen);
                device.setFullScreenWindow(fullScreen ? frame : null);
                if (!fullScreen && normalBounds != null) frame.setBounds(normalBounds);
                frame.setVisible(true);
                canvas.createBufferStrategy(2);
                canvas.requestFocus();
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new IllegalStateException("The window could not be changed", e.getCause());
        }
    }
}
