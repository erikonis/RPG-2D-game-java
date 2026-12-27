package rpg.world;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Walks around near its home, chases the player when it sees them, and gives up when they are too far away.
 * If something stands in between, it looks for a way around. Some also charge in a straight line.
 */
final class Chaser implements Mind {
    private enum State { CALM, CHASE, PREPARE, CHARGE, REST, RETURN }

    private static final double LEASH = 190;
    private static final double CHARGE_RANGE = 62;
    private static final int PATIENCE = 150;

    private final boolean charges;
    private State state = State.CALM;
    private int timer;
    private int unseen;
    private int nextCharge = 60;
    private double directionX;
    private double directionY;
    private Deque<int[]> path = new ArrayDeque<>();
    private int pathAge;

    Chaser(boolean charges) {
        this.charges = charges;
    }

    @Override
    public void think(Enemy self, World world) {
        Player player = world.player();
        if (timer > 0) timer--;
        if (nextCharge > 0) nextCharge--;
        switch (state) {
            case CALM -> {
                if (self.sees(player, world, self.type.sight)) {
                    self.notice(world);
                    state = State.CHASE;
                    unseen = 0;
                } else {
                    stroll(self, world);
                }
            }
            case CHASE -> chase(self, world, player);
            case PREPARE -> {
                if (timer == 0) {
                    state = State.CHARGE;
                    timer = 26;
                }
            }
            case CHARGE -> {
                self.walk(world.level(), directionX, directionY, self.type.speed * 3.4);
                if (timer == 0) {
                    state = State.REST;
                    timer = 45;
                    nextCharge = 110;
                }
            }
            case REST -> {
                if (timer == 0) state = State.CHASE;
            }
            case RETURN -> {
                follow(self, world, self.homeX, self.homeY, self.type.speed);
                if (Math.hypot(self.x - self.homeX, self.y - self.homeY) < 12) {
                    state = State.CALM;
                    self.heal(self.maxHealth());
                } else if (self.sees(player, world, self.type.sight * 0.7) && fromHome(player, self) < LEASH * 0.8) {
                    state = State.CHASE;
                }
            }
        }
    }

    private static double fromHome(Entity entity, Enemy self) {
        return Math.hypot(entity.x - self.homeX, entity.y - self.homeY);
    }

    private void chase(Enemy self, World world, Player player) {
        boolean seen = self.sees(player, world, self.type.sight * 1.6);
        unseen = seen ? 0 : unseen + 1;
        if (unseen > PATIENCE || fromHome(self, self) > LEASH || !player.isAlive()) {
            state = State.RETURN;
            path.clear();
            pathAge = 0;
            return;
        }
        double distance = self.distanceTo(player);
        if (charges && seen && nextCharge == 0 && distance < CHARGE_RANGE && distance > 18) {
            directionX = player.x - self.x;
            directionY = player.y - self.y;
            self.facing = Direction.of(directionX, directionY, self.facing);
            state = State.PREPARE;
            timer = 28;
            self.warn(28);
            return;
        }
        if (seen) {
            path.clear();
            self.go(world, player.x, player.y, self.type.speed);
        } else {
            follow(self, world, player.x, player.y, self.type.speed);
        }
    }

    private void stroll(Enemy self, World world) {
        if (timer == 0) {
            timer = 40 + world.random().nextInt(80);
            boolean rest = world.random().nextInt(3) == 0;
            double angle = world.random().nextDouble() * Math.PI * 2;
            // The further away from home, the more likely the next steps lead back.
            boolean back = fromHome(self, self) > 28;
            directionX = rest ? 0 : back ? self.homeX - self.x : Math.cos(angle);
            directionY = rest ? 0 : back ? self.homeY - self.y : Math.sin(angle);
        }
        self.walk(world.level(), directionX, directionY, self.type.speed * 0.5);
    }

    private void follow(Enemy self, World world, double toX, double toY, double speed) {
        if (pathAge-- <= 0) {
            pathAge = 30;
            path = Pathfinder.find(world.level(), Level.cell(self.x), Level.cell(self.y), Level.cell(toX), Level.cell(toY), 900);
        }
        int[] next = path.peek();
        if (next == null) {
            self.go(world, toX, toY, speed);
            return;
        }
        double x = Level.centre(next[0]);
        double y = Level.centre(next[1]);
        if (Math.hypot(x - self.x, y - self.y) < 3) path.poll();
        else self.go(world, x, y, speed);
    }
}
