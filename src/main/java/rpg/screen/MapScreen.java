package rpg.screen;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import rpg.screen.Controls.Action;
import rpg.view.Text;
import rpg.view.WorldView;
import rpg.world.Level;
import rpg.world.Prop;
import rpg.world.World;

/** The present level seen from far above. */
final class MapScreen extends Screen {
    private final World world;
    private final WorldView view;

    MapScreen(Game game, World world, WorldView view) {
        super(game);
        this.world = world;
        this.view = view;
    }

    @Override
    void update(Controls controls) {
        if (controls.cancels() || controls.confirms() || controls.isPressed(Action.MAP)) game.close();
    }

    @Override
    void draw(Graphics2D g) {
        Panel.dim(g, 160);
        BufferedImage ground = view.ground(world);
        double scale = Math.min(300.0 / ground.getWidth(), 160.0 / ground.getHeight());
        int width = (int) (ground.getWidth() * scale);
        int height = (int) (ground.getHeight() * scale);
        int left = (Game.WIDTH - width) / 2;
        int top = (Game.HEIGHT - height) / 2 + 6;
        Panel.draw(g, left - 8, top - 8, width + 16, height + 16);
        Text.centred(g, world.level().title, Game.WIDTH / 2, top - 22, Text.GOLD);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(ground, left, top, width, height, null);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        double cell = Level.CELL * scale;
        for (Prop prop : world.level().props()) {
            if (prop.solidRows() == 0) continue;
            boolean tree = prop.name().equals("tree") || prop.name().equals("bush");
            g.setColor(new Color(tree ? 0x3F7A3A : prop.name().startsWith("house") || prop.name().equals("mine") ? 0xD9713C : 0x7D6B5D));
            g.fillRect(left + (int) (prop.column() * cell), top + (int) (prop.row() * cell),
                    (int) Math.ceil(prop.width() * cell), (int) Math.ceil(prop.height() * cell));
        }
        if (System.nanoTime() / 300_000_000 % 3 != 0) {
            int x = left + (int) (world.player().x * scale);
            int y = top + (int) (world.player().y * scale);
            g.setColor(new Color(0x141B1B));
            g.fillRect(x - 3, y - 3, 7, 7);
            g.setColor(Color.WHITE);
            g.fillRect(x - 2, y - 2, 5, 5);
        }
    }
}
