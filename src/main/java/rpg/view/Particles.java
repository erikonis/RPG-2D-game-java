package rpg.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Short effects without influence on the game: sparks, smoke, numbers and falling leaves. */
final class Particles {
    private static final class Particle {
        double x, y, speedX, speedY, gravity;
        int age, life, size, rgb;
        String sheet;
        int frame, frames;
        String text;
    }

    private final List<Particle> all = new ArrayList<>();
    private final Random random = new Random();

    void effect(String name, double x, double y) {
        switch (name) {
            case "spark" -> burst(x, y, 7, 1.6, 14, new int[] {0xFFFFFF, 0xFFE08A, 0xFF9C4A});
            case "smoke" -> picture("effects/smoke", x, y, 32, 6, 24);
            case "heal" -> burst(x, y, 14, 0.9, 32, new int[] {0x9DE86B, 0xE6FFB8, 0xFFFFFF});
            case "blast" -> {
                for (int i = 0; i < 9; i++) picture("effects/smoke", x + random.nextInt(50) - 25, y + random.nextInt(40) - 25, 32, 6, 24 + i * 5);
                burst(x, y, 60, 3.2, 50, new int[] {0xFFFFFF, 0xFFC45A, 0xFF6A3A, 0xD9353F});
            }
            default -> throw new IllegalArgumentException("Unknown effect " + name);
        }
    }

    private void burst(double x, double y, int count, double speed, int life, int[] colours) {
        for (int i = 0; i < count; i++) {
            Particle p = new Particle();
            double angle = random.nextDouble() * Math.PI * 2;
            double force = speed * (0.4 + random.nextDouble() * 0.6);
            p.x = x;
            p.y = y;
            p.speedX = Math.cos(angle) * force;
            p.speedY = Math.sin(angle) * force - 0.4;
            p.gravity = 0.05;
            p.life = life / 2 + random.nextInt(life);
            p.size = 1 + random.nextInt(2);
            p.rgb = colours[random.nextInt(colours.length)];
            all.add(p);
        }
    }

    private void picture(String sheet, double x, double y, int size, int frames, int life) {
        Particle p = new Particle();
        p.sheet = sheet;
        p.x = x;
        p.y = y;
        p.size = size;
        p.frames = frames;
        p.life = life;
        all.add(p);
    }

    void number(String text, double x, double y) {
        Particle p = new Particle();
        p.text = text;
        p.x = x;
        p.y = y;
        p.speedY = -0.9;
        p.gravity = 0.03;
        p.life = 34;
        p.rgb = text.startsWith("-") ? Text.RED : Text.LIGHT;
        all.add(p);
    }

    /** A leaf that the wind carries through the picture. */
    void leaf(double x, double y) {
        Particle p = new Particle();
        p.sheet = "effects/leaf";
        p.x = x;
        p.y = y;
        p.speedX = -0.35 - random.nextDouble() * 0.3;
        p.speedY = 0.25 + random.nextDouble() * 0.2;
        p.size = 12;
        p.frames = -6;
        p.life = 300;
        all.add(p);
    }

    /** Glowing dust that rises from fire. */
    void ember(double x, double y) {
        Particle p = new Particle();
        p.x = x;
        p.y = y;
        p.speedX = random.nextDouble() * 0.3 - 0.15;
        p.speedY = -0.3 - random.nextDouble() * 0.4;
        p.size = 1;
        p.life = 50 + random.nextInt(40);
        p.rgb = random.nextBoolean() ? 0xFFC45A : 0xFF7A3A;
        all.add(p);
    }

    void clear() {
        all.clear();
    }

    void update() {
        for (Particle p : all) {
            p.age++;
            p.x += p.speedX;
            p.y += p.speedY;
            p.speedY += p.gravity;
        }
        all.removeIf(p -> p.age >= p.life);
    }

    void draw(Graphics2D g) {
        Composite before = g.getComposite();
        for (Particle p : all) {
            int x = (int) Math.round(p.x);
            int y = (int) Math.round(p.y);
            float left = 1 - (float) p.age / p.life;
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1, left * 2)));
            if (p.text != null) {
                Text.shadowed(g, p.text, x - Text.width(p.text) / 2, y, p.rgb);
            } else if (p.sheet != null && p.frames < 0) {
                g.drawImage(Images.frame(p.sheet, p.age / 8 % -p.frames, 0, 12, 7), x, y, null);
            } else if (p.sheet != null) {
                int frame = Math.min(p.frames - 1, p.age * p.frames / p.life);
                g.setComposite(before);
                g.drawImage(Images.frame(p.sheet, frame, 0, p.size, p.size), x - p.size / 2, y - p.size / 2, null);
            } else {
                g.setColor(new Color(p.rgb));
                g.fillRect(x, y, p.size, p.size);
            }
        }
        g.setComposite(before);
    }
}
