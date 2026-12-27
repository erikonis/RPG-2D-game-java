package rpg.screen;

import java.awt.Graphics2D;

/** One layer of the display, such as the game itself or a menu above it. Only the uppermost one receives keys. */
abstract class Screen {
    protected final Game game;

    protected Screen(Game game) {
        this.game = game;
    }

    /** Called in every step, also while another screen lies above. Only for things that move by themselves. */
    void animate() {
    }

    abstract void update(Controls controls);

    abstract void draw(Graphics2D g);
}
