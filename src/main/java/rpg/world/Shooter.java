package rpg.world;

/** Keeps its distance and shoots. If the player comes close, it backs away. */
final class Shooter implements Mind {
    private static final double NEAR = 55;
    private static final double FAR = 95;
    private int reload = 60;
    private boolean awake;
    private int side = 1;

    @Override
    public void think(Enemy self, World world) {
        Player player = world.player();
        boolean seen = self.sees(player, world, self.type.sight);
        if (!seen) {
            awake = false;
            if (Math.hypot(self.x - self.homeX, self.y - self.homeY) > 8) self.go(world, self.homeX, self.homeY, self.type.speed * 0.6);
            return;
        }
        if (!awake) {
            awake = true;
            self.notice(world);
            reload = 45;
        }
        double dx = player.x - self.x;
        double dy = player.y - self.y;
        double distance = Math.max(1, Math.hypot(dx, dy));
        if (reload == 14) self.warn(14);
        if (--reload > 14) {
            if (distance < NEAR) self.walk(world.level(), -dx, -dy, self.type.speed);
            else if (distance > FAR) self.walk(world.level(), dx, dy, self.type.speed);
            else self.walk(world.level(), -dy * side, dx * side, self.type.speed * 0.6);
        }
        self.facing = Direction.of(dx, dy, self.facing);
        if (reload <= 0) {
            world.level().add(new Shot("energy-ball", self.x, self.y - 2, dx / distance * 1.9, dy / distance * 1.9, self.type.damage));
            world.sound("magic");
            reload = 95;
            side = -side;
        }
    }
}
